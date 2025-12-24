# 离线资源下载指南

## 📋 概述

本文档说明如何准备Windows 10内网开发所需的所有离线资源。

## 🚀 快速准备（推荐）

运行一键准备脚本：

```bash
cd offline/scripts
./prepare-all.sh
```

脚本会自动：
- ✅ 下载所有Maven依赖
- ✅ 拉取并保存Docker镜像
- ✅ 打包项目源代码
- ✅ 显示软件下载指南

## 📦 手动准备步骤

### 步骤1：准备Maven依赖

```bash
cd offline/scripts
./prepare-maven-dependencies.sh
```

或手动执行：

```bash
# 在项目根目录
mvn dependency:go-offline
cp -r ~/.m2/repository offline/maven-repository/
```

**预计大小**: 500MB - 2GB

### 步骤2：准备Docker镜像（如果使用Docker）

```bash
cd offline/scripts
./prepare-docker-images.sh
```

或手动执行：

```bash
docker pull ultralytics/ultralytics:latest
docker save ultralytics/ultralytics:latest -o offline/docker-images/ultralytics-ultralytics-latest.tar
```

**预计大小**: ~1GB

### 步骤3：准备项目源代码

```bash
cd offline/scripts
./prepare-project-source.sh
```

**预计大小**: ~50MB

### 步骤4：下载软件安装包

需要手动下载以下软件：

#### 1. JDK 17

- **下载地址**: https://adoptium.net/temurin/releases/?version=17
- **选择**: Windows x64, JDK, .msi格式
- **文件名**: `OpenJDK17U-jdk_x64_windows_hotspot_17.x.x_x.msi`
- **保存到**: `offline/software/jdk/`
- **大小**: ~150MB

#### 2. Maven 3.9.x

- **下载地址**: https://maven.apache.org/download.cgi
- **选择**: Binary zip archive
- **文件名**: `apache-maven-3.9.x-bin.zip`
- **保存到**: `offline/software/maven/`
- **大小**: ~10MB

#### 3. MySQL 8.0

- **下载地址**: https://dev.mysql.com/downloads/mysql/
- **选择**: Windows (x86, 64-bit), MSI Installer
- **文件名**: `mysql-installer-community-8.0.x.x.msi`
- **保存到**: `offline/software/mysql/`
- **大小**: ~400MB

#### 4. Docker Desktop（可选）

- **下载地址**: https://www.docker.com/products/docker-desktop/
- **文件名**: `Docker Desktop Installer.exe`
- **保存到**: `offline/software/docker/`
- **大小**: ~500MB
- **注意**: 需要Windows 10 Pro/Enterprise/Education

## 📁 最终目录结构

```
offline/
├── README.md
├── DOWNLOAD_GUIDE.md
├── software/
│   ├── jdk/
│   │   └── OpenJDK17U-jdk_x64_windows_hotspot_17.x.x_x.msi
│   ├── maven/
│   │   └── apache-maven-3.9.x-bin.zip
│   ├── mysql/
│   │   └── mysql-installer-community-8.0.x.x.msi
│   └── docker/
│       └── Docker Desktop Installer.exe
├── maven-repository/
│   └── (完整的Maven本地仓库)
├── docker-images/
│   └── ultralytics-ultralytics-latest.tar
├── project-source/
│   └── yolo-detection-backend.zip
└── scripts/
    ├── prepare-all.sh
    ├── prepare-maven-dependencies.sh
    ├── prepare-docker-images.sh
    ├── prepare-project-source.sh
    └── download-software.sh
```

## 📊 资源大小估算

| 资源 | 大小 | 必需 |
|------|------|------|
| JDK 17 | ~150MB | ✅ |
| Maven | ~10MB | ✅ |
| MySQL | ~400MB | ✅ |
| Docker Desktop | ~500MB | ⚠️ |
| Maven仓库 | 500MB-2GB | ✅ |
| Docker镜像 | ~1GB | ⚠️ |
| 项目源码 | ~50MB | ✅ |
| **总计** | **2.5-4GB** | |

## ✅ 验证清单

准备完成后，检查以下内容：

- [ ] `software/jdk/` 中有JDK安装包
- [ ] `software/maven/` 中有Maven安装包
- [ ] `software/mysql/` 中有MySQL安装包
- [ ] `software/docker/` 中有Docker安装包（可选）
- [ ] `maven-repository/` 目录存在且包含依赖
- [ ] `docker-images/` 中有镜像文件（如果使用Docker）
- [ ] `project-source/` 中有项目ZIP包

## 🚚 传输到内网

将所有 `offline/` 目录内容复制到Windows 10内网机器：

- **方式1**: U盘/移动硬盘
- **方式2**: 内网文件服务器
- **方式3**: 光盘刻录
- **方式4**: 其他内网传输方式

## 📝 使用说明

在内网Windows 10机器上：

1. 解压项目源代码
2. 安装软件（JDK、Maven、MySQL、Docker）
3. 配置Maven使用离线仓库
4. 加载Docker镜像（如果使用）
5. 按照 `docs/windows-intranet-development.md` 进行配置

详细步骤请参考：
- [Windows内网开发指南](../docs/windows-intranet-development.md)
- [内网环境检查清单](../docs/intranet-setup-checklist.md)

---

**最后更新**: 2024年12月

