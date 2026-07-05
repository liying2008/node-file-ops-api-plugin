package io.jenkins.plugins.nodefileops.web;

import hudson.Extension;
import hudson.FilePath;
import hudson.model.Node;
import hudson.model.RootAction;
import io.jenkins.plugins.nodefileops.audit.Audit;
import io.jenkins.plugins.nodefileops.security.NodeFileOpsPermissions;
import io.jenkins.plugins.nodefileops.service.FileConflictStrategy;
import io.jenkins.plugins.nodefileops.service.FileEntry;
import io.jenkins.plugins.nodefileops.service.InvalidParameterException;
import io.jenkins.plugins.nodefileops.service.NodeInfo;
import io.jenkins.plugins.nodefileops.service.NodeNotFoundException;
import io.jenkins.plugins.nodefileops.service.NodeOfflineException;
import io.jenkins.plugins.nodefileops.service.PathEmptyException;
import io.jenkins.plugins.nodefileops.service.PermissionDeniedException;
import io.jenkins.plugins.nodefileops.util.EncoderUtils;
import io.jenkins.plugins.nodefileops.util.HttpResponses;
import io.jenkins.plugins.nodefileops.util.NodeUtils;
import io.jenkins.plugins.nodefileops.util.PathUtils;
import jenkins.model.Jenkins;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.io.FileExistsException;
import org.kohsuke.stapler.HttpResponse;
import org.kohsuke.stapler.QueryParameter;
import org.kohsuke.stapler.StaplerRequest;
import org.kohsuke.stapler.StaplerResponse;
import org.kohsuke.stapler.WebMethod;
import org.kohsuke.stapler.verb.DELETE;
import org.kohsuke.stapler.verb.GET;
import org.kohsuke.stapler.verb.POST;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletResponse;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.NotDirectoryException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

@Extension
public class NodeFileOpsAction implements RootAction {
    private static final Logger LOGGER = Logger.getLogger(NodeFileOpsAction.class.getName());

    // Trigger Jenkins to load permission definitions at startup
    static {
        NodeFileOpsPermissions.init();
    }

    @Override
    public String getUrlName() {
        return "node-file-ops";
    }

    @Override
    public String getDisplayName() {
        return null;
    }

    @Override
    public String getIconFileName() {
        return null;
    }

    /* ========== REST APIs ========== */

    @SuppressWarnings("lgtm[jenkins/no-permission-check]")
    @GET
    @WebMethod(name = "nodes")
    public HttpResponse doListNodes() {
        List<NodeInfo> result = new ArrayList<>();
        Jenkins jenkins = Jenkins.get();

        // 1. handle built-in node
        result.add(NodeBasicOperation.getNodeInfo(jenkins));

        // 2. handle all agents
        for (Node node : jenkins.getNodes()) {
            result.add(NodeBasicOperation.getNodeInfo(node));
        }

        return HttpResponses.json(JSONArray.fromObject(result));
    }

    @SuppressWarnings("lgtm[jenkins/no-permission-check]")
    @GET
    @WebMethod(name = "node")
    public HttpResponse doGetNode(@QueryParameter(value = "node") String nodeName) {
        if (nodeName == null) {
            return HttpResponses.errorText(HttpServletResponse.SC_BAD_REQUEST, "Required Query parameter node is missing");
        }
        Node node = NodeUtils.getNode(nodeName);
        NodeInfo nodeInfo = NodeBasicOperation.getNodeInfo(node);
        return HttpResponses.json(JSONObject.fromObject(nodeInfo));
    }

    /**
     * WEB API: Get the list of files under the specified path of the specified node.
     * NOTE: Do not use `required=true` in `@QueryParameter` to indicate required parameters, because when using this method,
     * when the request is missing required parameters, Jenkins will return a default 500 error page. There is no clear error message prompt, which is not user-friendly.
     * The read and delete methods below are for the same reason.
     *
     * @param nodeName required, node name
     * @param path     required, path in the node
     * @return HttpResponse
     */
    @SuppressWarnings("lgtm[jenkins/no-permission-check]")
    @GET
    @WebMethod(name = "list")
    public HttpResponse doListFiles(
        @QueryParameter(value = "node") String nodeName,
        @QueryParameter String path
    ) {
        Audit.audit(nodeName, "list", path);
        SinglePathOperation operation = new SinglePathOperation(nodeName, path);
        try {
            operation.checkParameters();
            operation.checkPermission(NodeFileOpsPermissions.LIST);
            List<FileEntry> entries = operation.listFiles();
            return HttpResponses.json(JSONArray.fromObject(entries));
        } catch (InvalidParameterException | PathEmptyException | NotDirectoryException e) {
            return HttpResponses.errorText(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (NodeNotFoundException e) {
            return HttpResponses.errorText(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (PermissionDeniedException e) {
            return HttpResponses.forbidden();
        } catch (NodeOfflineException | IOException | InterruptedException e) {
            LOGGER.warning("Failed to list files: " + e.getMessage());
            return HttpResponses.errorText(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to list files: " + e.getMessage());
        }
    }

    @SuppressWarnings("lgtm[jenkins/no-permission-check]")
    @GET
    @WebMethod(name = "file")
    public HttpResponse doReadFile(
        @QueryParameter(value = "node") String nodeName,
        @QueryParameter String path
    ) {
        Audit.audit(nodeName, "read", path);
        SinglePathOperation operation = new SinglePathOperation(nodeName, path);
        try {
            operation.checkParameters();
            operation.checkPermission(NodeFileOpsPermissions.READ_FILE);
            Node node = operation.getNode();
            FilePath filePath = node.createPath(path);
            if (filePath == null) {
                return HttpResponses.errorText(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, nodeName + ": is offline");
            }
            return new HttpResponse() {
                @Override
                public void generateResponse(StaplerRequest req, StaplerResponse rsp, Object node) throws IOException, ServletException {
                    try {
                        if (!filePath.exists()) {
                            // NOTE: We don't use `rsp.sendError` because it responds with an HTML page, which is not convenient for the requester to parse and handle.
                            // The same applies below.
                            HttpResponses.generateErrorText(rsp, HttpServletResponse.SC_NOT_FOUND, "File not found");
                            return;
                        }
                        if (filePath.isDirectory()) {
                            HttpResponses.generateErrorText(rsp, HttpServletResponse.SC_BAD_REQUEST, "Not a file");
                            return;
                        }
                        String filename = filePath.getName();
                        rsp.setHeader("Content-Disposition",
                            "attachment; filename=" + EncoderUtils.encodeUrl(filename));
                        rsp.serveFile(req, filePath.toURI().toURL());
                    } catch (InterruptedException e) {
                        LOGGER.warning("Failed to read file: " + e.getMessage());
                        HttpResponses.generateErrorText(rsp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to read file: " + e.getMessage());
                        return;
                    }
                }
            };
        } catch (InvalidParameterException e) {
            return HttpResponses.errorText(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (NodeNotFoundException e) {
            return HttpResponses.errorText(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (PermissionDeniedException e) {
            return HttpResponses.forbidden();
        }
    }

    @SuppressWarnings("lgtm[jenkins/no-permission-check]")
    @POST
    @WebMethod(name = "file")
    public HttpResponse doWriteFile(
        @QueryParameter("node") String nodeName,
        @QueryParameter String path,
        @QueryParameter Boolean isDir,
        @QueryParameter String strategy,
        StaplerRequest req
    ) {
        Audit.audit(nodeName, "write", path);
        boolean pIsDir = Boolean.TRUE.equals(isDir);
        FileConflictStrategy pStrategy = FileConflictStrategy.fromString(strategy);
        FileItem fileItem;
        try {
            fileItem = req.getFileItem("file");
        } catch (ServletException | IOException e) {
            LOGGER.warning("Parse file param error: " + e.getMessage());
            return HttpResponses.errorText(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }

        try {
            SinglePathOperation operation = new SinglePathOperation(nodeName, path);
            operation.checkParameters();
            operation.checkPermission(NodeFileOpsPermissions.WRITE_FILE);
            operation.writeFile(pIsDir, fileItem, pStrategy);
            return HttpResponses.status(HttpServletResponse.SC_OK);
        } catch (FileExistsException e) {
            LOGGER.warning("Failed to write file: " + e.getMessage());
            return HttpResponses.errorText(HttpServletResponse.SC_CONFLICT, e.getMessage());
        } catch (InvalidParameterException | PathEmptyException e) {
            return HttpResponses.errorText(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (NodeNotFoundException e) {
            return HttpResponses.errorText(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (PermissionDeniedException e) {
            return HttpResponses.forbidden();
        } catch (NodeOfflineException | IOException | InterruptedException e) {
            LOGGER.warning("Failed to write file: " + e.getMessage());
            return HttpResponses.errorText(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to write file: " + e.getMessage());
        }
    }

    @SuppressWarnings("lgtm[jenkins/no-permission-check]")
    @POST
    @WebMethod(name = "files")
    public HttpResponse doWriteFiles(
        @QueryParameter("node") String nodeName,
        @QueryParameter String basePath,
        @QueryParameter String strategy,
        StaplerRequest req
    ) {
        FileConflictStrategy pStrategy = FileConflictStrategy.fromString(strategy);
        List<FileItem> fileItemList = new ArrayList<>();
        try {
            FileItem file = req.getFileItem("file");
            if (file != null) {
                fileItemList.add(file);
            }
            // for multiple files, the name of file item is file0(maybe omitted), file1, file2, ...
            file = req.getFileItem("file0");
            if (file != null) {
                fileItemList.add(file);
            }
            int index = 0;
            while (true) {
                index++;
                file = req.getFileItem("file" + index);
                if (file == null) {
                    break;
                }
                fileItemList.add(file);
            }
        } catch (ServletException | IOException e) {
            LOGGER.warning("Parse file params error: " + e.getMessage());
            return HttpResponses.errorText(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }

        String[] paths = new String[fileItemList.size()];
        FileItem[] fileItems = new FileItem[fileItemList.size()];
        for (int i = 0; i < fileItemList.size(); i++) {
            paths[i] = PathUtils.joinPath(basePath, fileItemList.get(i).getName());
            fileItems[i] = fileItemList.get(i);
        }

        Audit.audit(nodeName, "write", String.join(", ", paths));

        try {
            MultiPathOperation operation = new MultiPathOperation(nodeName, paths);
            operation.checkParameters();
            operation.checkPermission(NodeFileOpsPermissions.WRITE_FILE);
            operation.writeFiles(fileItems, pStrategy);
            return HttpResponses.status(HttpServletResponse.SC_OK);
        } catch (FileExistsException e) {
            LOGGER.warning("Failed to write files: " + e.getMessage());
            return HttpResponses.errorText(HttpServletResponse.SC_CONFLICT, e.getMessage());
        } catch (InvalidParameterException e) {
            return HttpResponses.errorText(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (NodeNotFoundException e) {
            return HttpResponses.errorText(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (PermissionDeniedException e) {
            return HttpResponses.forbidden();
        } catch (NodeOfflineException | IOException | InterruptedException e) {
            LOGGER.warning("Failed to write files: " + e.getMessage());
            return HttpResponses.errorText(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to write files: " + e.getMessage());
        }
    }

    @SuppressWarnings("lgtm[jenkins/no-permission-check]")
    @POST
    @WebMethod(name = "copyFile")
    public HttpResponse doCopyFile(
        @QueryParameter("node") String nodeName,
        @QueryParameter String source,
        @QueryParameter String target,
        @QueryParameter String strategy
    ) {
        Audit.audit(nodeName, "copy", source + " -> " + target);
        FileConflictStrategy pStrategy = FileConflictStrategy.fromString(strategy);

        try {
            PairPathOperation operation = new PairPathOperation(nodeName, source, target);
            operation.checkParameters();
            operation.checkPermission(NodeFileOpsPermissions.READ_FILE, source);
            operation.checkPermission(NodeFileOpsPermissions.WRITE_FILE, target);
            operation.copyFile(pStrategy);
            return HttpResponses.status(HttpServletResponse.SC_OK);
        } catch (FileExistsException e) {
            LOGGER.warning("Failed to copy file: " + e.getMessage());
            return HttpResponses.errorText(HttpServletResponse.SC_CONFLICT, e.getMessage());
        } catch (FileNotFoundException e) {
            LOGGER.warning("Failed to copy file: " + e.getMessage());
            return HttpResponses.errorText(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (InvalidParameterException e) {
            return HttpResponses.errorText(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (NodeNotFoundException e) {
            return HttpResponses.errorText(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (PermissionDeniedException e) {
            return HttpResponses.forbidden();
        } catch (NodeOfflineException | IOException | InterruptedException e) {
            LOGGER.warning("Failed to copy file: " + e.getMessage());
            return HttpResponses.errorText(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to copy file: " + e.getMessage());
        }
    }

    @SuppressWarnings("lgtm[jenkins/no-permission-check]")
    @POST
    @WebMethod(name = "moveFile")
    public HttpResponse doMoveFile(
        @QueryParameter("node") String nodeName,
        @QueryParameter String source,
        @QueryParameter String target,
        @QueryParameter String strategy
    ) {
        Audit.audit(nodeName, "move", source + " -> " + target);
        FileConflictStrategy pStrategy = FileConflictStrategy.fromString(strategy);

        try {
            PairPathOperation operation = new PairPathOperation(nodeName, source, target);
            operation.checkParameters();
            operation.checkPermission(NodeFileOpsPermissions.READ_FILE, source);
            operation.checkPermission(NodeFileOpsPermissions.DELETE_FILE, source);
            operation.checkPermission(NodeFileOpsPermissions.WRITE_FILE, target);
            operation.moveFile(pStrategy);
            return HttpResponses.status(HttpServletResponse.SC_OK);
        } catch (FileExistsException e) {
            LOGGER.warning("Failed to move file: " + e.getMessage());
            return HttpResponses.errorText(HttpServletResponse.SC_CONFLICT, e.getMessage());
        } catch (FileNotFoundException e) {
            LOGGER.warning("Failed to move file: " + e.getMessage());
            return HttpResponses.errorText(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (InvalidParameterException e) {
            return HttpResponses.errorText(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (NodeNotFoundException e) {
            return HttpResponses.errorText(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (PermissionDeniedException e) {
            return HttpResponses.forbidden();
        } catch (NodeOfflineException | IOException | InterruptedException e) {
            LOGGER.warning("Failed to move file: " + e.getMessage());
            return HttpResponses.errorText(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to move file: " + e.getMessage());
        }
    }

    @SuppressWarnings("lgtm[jenkins/no-permission-check]")
    @DELETE
    @WebMethod(name = "file")
    public HttpResponse doDeleteFile(
        @QueryParameter(value = "node") String nodeName,
        @QueryParameter String path,
        @QueryParameter Boolean recursive
    ) {
        Audit.audit(nodeName, "delete", path);

        try {
            SinglePathOperation operation = new SinglePathOperation(nodeName, path);
            operation.checkParameters();
            operation.checkPermission(NodeFileOpsPermissions.DELETE_FILE);
            operation.deleteFile(Boolean.TRUE.equals(recursive));
            return HttpResponses.status(HttpServletResponse.SC_NO_CONTENT);
        } catch (FileNotFoundException e) {
            LOGGER.warning("Failed to delete file: " + e.getMessage());
            return HttpResponses.errorText(HttpServletResponse.SC_GONE, e.getMessage());
        } catch (InvalidParameterException | PathEmptyException e) {
            return HttpResponses.errorText(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (NodeNotFoundException e) {
            return HttpResponses.errorText(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (PermissionDeniedException e) {
            return HttpResponses.forbidden();
        } catch (NodeOfflineException | IOException | InterruptedException e) {
            LOGGER.warning("Failed to delete file: " + e.getMessage());
            return HttpResponses.errorText(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to delete file: " + e.getMessage());
        }
    }

    @SuppressWarnings("lgtm[jenkins/no-permission-check]")
    @DELETE
    @WebMethod(name = "files")
    public HttpResponse doDeleteFiles(
        @QueryParameter(value = "node") String nodeName,
        @QueryParameter String[] paths,
        @QueryParameter Boolean recursive
    ) {
        Audit.audit(nodeName, "delete", String.join(", ", paths));
        boolean pRecursive = Boolean.TRUE.equals(recursive);

        try {
            MultiPathOperation operation = new MultiPathOperation(nodeName, paths);
            operation.checkParameters();
            operation.checkPermission(NodeFileOpsPermissions.DELETE_FILE);
            operation.deleteFiles(pRecursive);
            return HttpResponses.status(HttpServletResponse.SC_NO_CONTENT);
        } catch (FileNotFoundException e) {
            LOGGER.warning("Failed to delete files: " + e.getMessage());
            return HttpResponses.errorText(HttpServletResponse.SC_GONE, e.getMessage());
        } catch (InvalidParameterException e) {
            return HttpResponses.errorText(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (NodeNotFoundException e) {
            return HttpResponses.errorText(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (PermissionDeniedException e) {
            return HttpResponses.forbidden();
        } catch (NodeOfflineException | IOException | InterruptedException e) {
            LOGGER.warning("Failed to delete files: " + e.getMessage());
            return HttpResponses.errorText(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to delete files: " + e.getMessage());
        }
    }
}
