package io.jenkins.plugins.nodefileops.util;

import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.kohsuke.stapler.HttpResponse;
import org.kohsuke.stapler.StaplerRequest;
import org.kohsuke.stapler.StaplerResponse;

import javax.servlet.ServletException;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

public class HttpResponses extends hudson.util.HttpResponses {
    public static void generateErrorText(StaplerResponse rsp, int code, String text) throws IOException, ServletException {
        rsp.setStatus(code);
        rsp.setContentType("text/plain;charset=UTF-8");
        PrintWriter pw = rsp.getWriter();
        pw.print(text);
        pw.flush();
    }

    public static HttpResponse errorText(final int code, final String text) {
        return new HttpResponse() {
            @Override
            public void generateResponse(StaplerRequest req, StaplerResponse rsp, Object node) throws IOException, ServletException {
                generateErrorText(rsp, code, text);
            }
        };
    }

    public static HttpResponse json(final JSONObject json) {
        return new HttpResponse() {
            @Override
            public void generateResponse(StaplerRequest req, StaplerResponse rsp, Object node) throws IOException, ServletException {
                byte[] bytes = json.toString().getBytes(StandardCharsets.UTF_8);
                rsp.setContentType("application/json; charset=UTF-8");
                rsp.setContentLength(bytes.length);
                rsp.getOutputStream().write(bytes);
            }
        };
    }

    public static HttpResponse json(final JSONArray json) {
        return new HttpResponse() {
            @Override
            public void generateResponse(StaplerRequest req, StaplerResponse rsp, Object node) throws IOException, ServletException {
                byte[] bytes = json.toString().getBytes(StandardCharsets.UTF_8);
                rsp.setContentType("application/json; charset=UTF-8");
                rsp.setContentLength(bytes.length);
                rsp.getOutputStream().write(bytes);
            }
        };
    }
}
