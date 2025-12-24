# 离线资源目录说明

本目录用于存放Windows 10内网开发所需的所有离线资源。

## 📁 目录结构

```
offline/
├── README.md                    # 本说明文件
├── software/                    # 软件安装包
│   ├── jdk/                     # JDK安装包
│   ├── maven/                   # Maven安装包
│   ├── mysql/                   # MySQL安装包
│   └── docker/                 # Docker Desktop安装包
├── maven-repository/            # Maven本地仓库（完整依赖）
├── docker-images/               # Docker镜像文件
├── project-source/              # 项目源代码（打包）
└── scripts/                     # 下载和准备脚本
```

## 📦 需要下载的资源

### 1. JDK 17

**下载地址**: https://adoptium.net/temurin/releases/?version=17

**文件信息**:
- Windows x64, JDK, .msi格式
- 文件名: `OpenJDK17U-jdk_x64_windows_hotspot_17.x.x_x.msi`
- 大小: ~150MB
- 保存位置: `software/jdk/`

### 2. Maven 3.9.x

**下载地址**: https://maven.apache.org/download.cgi

**文件信息**:
- Binary zip archive
- 文件名: `apache-maven-3.9.x-bin.zip`
- 大小: ~10MB
- 保存位置: `software/maven/`

### 3. MySQL 8.0

**下载地址**: https://dev.mysql.com/downloads/mysql/

**文件信息**:
- Windows (x86, 64-bit), MSI Installer
- 文件名: `mysql-installer-community-8.0.x.x.msi`
- 大小: ~400MB
- 保存位置: `software/mysql/`

### 4. Docker Desktop（可选）

**下载地址**: https://www.docker.com/products/docker-desktop/

**文件信息**:
- Docker Desktop for Windows
- 文件名: `Docker Desktop Installer.exe`
- 大小: ~500MB
- 保存位置: `software/docker/`
- **注意**: 需要Windows 10 Pro/Enterprise/Education

## 🔧 准备Maven依赖

运行脚本下载所有Maven依赖：

```bash
cd scripts
./prepare-maven-dependencies.sh
```

或手动执行：

```bash
cd ..
mvn dependency:go-offline
cp -r ~/.m2/repository offline/maven-repository/
```

## 🐳 准备Docker镜像

运行脚本下载Docker镜像：

```bash
cd scripts
./prepare-docker-images.sh
```

或手动执行：

```bash
docker pull ultralytics/ultralytics:latest
docker save ultralytics/ultralytics:latest -o offline/docker-images/ultralytics-ultralytics-latest.tar
```

## 📝 准备项目源代码

运行脚本打包项目：

```bash
cd scripts
./prepare-project-source.sh
```

## 📋 检查清单

- [ ] JDK 17安装包已下载到 `software/jdk/`
- [ ] Maven安装包已下载到 `software/maven/`
- [ ] MySQL安装包已下载到 `software/mysql/`
- [ ] Docker Desktop安装包已下载到 `software/docker/`（可选）
- [ ] Maven依赖已准备到 `maven-repository/`
- [ ] Docker镜像已保存到 `docker-images/`
- [ ] 项目源代码已打包到 `project-source/`

## 🚀 使用说明

将所有 `offline/` 目录内容复制到Windows 10内网机器，然后按照 `docs/windows-intranet-development.md` 进行部署。

---

**最后更新**: 2024年12月

