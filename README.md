# Node File Ops Plugin

[![Jenkins Plugin](https://img.shields.io/jenkins/plugin/v/node-file-ops-api-plugin.svg)](https://plugins.jenkins.io/node-file-ops-api-plugin/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

A Jenkins plugin that provides Web APIs to browse and manage files on Jenkins nodes.

## Introduction

The Node File Ops plugin enables users to list, view, upload, delete, copy, and move files on any Jenkins node directly. This is particularly useful for:

For a more user-friendly experience, consider using the [Node File Browser Plugin](https://plugins.jenkins.io/node-file-browser-plugin/).

- Debugging build issues by examining workspace files
- Managing configuration files on agents
- Downloading build artifacts directly from nodes
- Performing file operations without SSH access to the node

## Features

- **File Browsing**: Navigate directory structures with metadata (size, modified time, ~~permissions~~)
- **File Operations**:
  - Read/download files
  - Write/upload files
  - Delete files and directories (recursive option available)
  - Copy files
  - Move/rename files
- **Multi-file Operations**: Batch upload and batch delete
- **Multi-node Support**: Browse both built-in node and all connected agents
- **Fine-grained Permissions**: Computer-scoped permissions for list, read, write, and delete operations
- **Path-based Authorization**: Configure allowed root paths per node

## Getting Started

### Prerequisites

- Jenkins 2.319.3 or later
- Java 8 or later

### Installation

1. Go to **Manage Jenkins** → **Manage Plugins**
2. Click on the **Available** tab
3. Search for "Node File Ops"
4. Select the plugin and click **Install without restart**

Alternatively, download the `.hpi` file from [Jenkins Plugin Repository](https://plugins.jenkins.io/node-file-ops-api-plugin/) and upload it via **Manage Jenkins** → **Manage Plugins** → **Advanced** → **Upload Plugin**.

## Configuration

### Node-Level Configuration

Configure the file ops for each node:

1. Navigate to **Manage Jenkins** → **Manage Nodes**
2. Click on a node name
3. Click **Configure**
4. Find the "Node File Ops" section

**Options:**

| Option | Description                                           |
|--------|-------------------------------------------------------|
| Enabled | Enable or disable file ops for this node              |
| Allowed Roots | List of root paths that can be browsed (one per line) |
| Principal Authorizations | Define user/group permissions for specific paths      |

### Authorization Configuration

For each principal (user or group), you can configure:

| Permission | Description |
|------------|-------------|
| List | Browse directory contents |
| Read | View and download files |
| Write | Upload and modify files |
| Delete | Remove files and directories |

### Conflict Resolution Strategies

When writing, copying, or moving files, the following strategies are available:

| Strategy  | Behavior |
|-----------|----------|
| fail      | Return an error if the target file exists (default) |
| overwrite | Replace the existing file |
| ignore    | Keep the existing file, skip the operation |
| rename    | Generate a unique filename (e.g., `file (1).txt`) |

## REST API

The plugin exposes REST APIs for programmatic access:

### List Nodes
```
GET /node-file-ops/nodes
```

### Get Node Info
```
GET /node-file-ops/node?node=<nodeName>
```

### List Files
```
GET /node-file-ops/list?node=<nodeName>&path=<path>
```

### Read File
```
GET /node-file-ops/file?node=<nodeName>&path=<filePath>
```

### Write File
```
POST /node-file-ops/file?node=<nodeName>&path=<filePath>&strategy=<strategy>
Content-Type: multipart/form-data

file: <file content>
```

### Write Multiple Files
```
POST /node-file-ops/files?node=<nodeName>&paths=<paths>&strategy=<strategy>
Content-Type: multipart/form-data

files: <files>
```

### Delete File
```
DELETE /node-file-ops/file?node=<nodeName>&path=<path>&recursive=<true|false>
```

### Delete Multiple Files
```
DELETE /node-file-ops/files?node=<nodeName>&paths=<paths>&recursive=<true|false>
```

### Copy File
```
POST /node-file-ops/copyFile?node=<nodeName>&source=<sourcePath>&target=<targetPath>&strategy=<strategy>
```

### Move File
```
POST /node-file-ops/moveFile?node=<nodeName>&source=<sourcePath>&target=<targetPath>&strategy=<strategy>
```

## Permissions

The plugin adds the following permissions to Jenkins:

| Permission                     | Description |
|--------------------------------|-------------|
| Node File Ops - List       | Browse directories on nodes |
| Node File Ops - ReadFile   | Read files on nodes |
| Node File Ops - WriteFile  | Write files on nodes |
| Node File Ops - DeleteFile | Delete files on nodes |

These permissions are **computer-scoped**, meaning they can be granted:
- Globally for all nodes
- Per individual node

Use Jenkins' standard authorization strategies (e.g., Matrix-based security, Role-based strategy) to configure permissions.

## Security Considerations

- **Path Validation**: All paths are validated against configured allowed roots
- **Permission Checks**: Every operation requires appropriate permission
- **Audit Logging**: All file operations are logged with user, node, action, and path

## Building from Source

```bash
# Clone the repository
git clone https://github.com/jenkinsci/node-file-ops-api-plugin.git
cd node-file-ops-api-plugin

# Build the plugin
# Set JAVA_HOME to JDK 8
mvn clean package
```

The `.hpi` file will be generated in `target/node-file-ops-api.hpi`.

## Development

### Project Structure

```
├── src/main/java/io/jenkins/plugins/nodefileops/
│   ├── web/           # REST API endpoints
│   ├── service/       # Business logic
│   ├── security/      # Permission management
│   ├── config/        # Configuration classes
│   ├── audit/         # Audit logging
│   └── util/          # Utility classes
├── src/main/resources/
│   └── io/jenkins/plugins/nodefileops/
│       └── web/       # Jelly views and resources
└── pom.xml            # Maven configuration
```

## Issues

Report issues and enhancements in the [GitHub Issues](https://github.com/jenkinsci/node-file-ops-api-plugin/issues).

## Contributing

Refer to the [contribution guidelines](https://github.com/jenkinsci/.github/blob/master/CONTRIBUTING.md) for Jenkins plugins.

## License

Licensed under the MIT License. See [LICENSE.md](LICENSE.md) for details.
