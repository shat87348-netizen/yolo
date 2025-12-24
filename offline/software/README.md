# 软件安装包下载说明

本目录用于存放Windows 10内网开发所需的软件安装包。

## 📦 需要下载的软件

### 1. JDK 17

**下载地址**: https://adoptium.net/temurin/releases/?version=17

**下载步骤**:
1. 访问上述地址
2. 选择: **Windows x64**, **JDK**, **.msi**格式
3. 点击下载
4. 保存到: `offline/software/jdk/`

**文件信息**:
- 文件名: `OpenJDK17U-jdk_x64_windows_hotspot_17.x.x_x.msi`
- 大小: ~150MB
- 版本: 17.x.x (LTS)

### 2. Maven 3.9.x

**下载地址**: https://maven.apache.org/download.cgi

**下载步骤**:
1. 访问上述地址
2. 找到 **apache-maven-3.9.x** 版本
3. 下载 **Binary zip archive**
4. 保存到: `offline/software/maven/`

**文件信息**:
- 文件名: `apache-maven-3.9.x-bin.zip`
- 大小: ~10MB
- 版本: 3.9.x

### 3. MySQL 8.0

**下载地址**: https://dev.mysql.com/downloads/mysql/

**下载步骤**:
1. 访问上述地址
2. 选择: **Windows (x86, 64-bit)**
3. 选择: **MSI Installer**
4. 点击下载（可能需要登录或注册）
5. 保存到: `offline/software/mysql/`

**文件信息**:
- 文件名: `mysql-installer-community-8.0.x.x.msi`
- 大小: ~400MB
- 版本: 8.0.x

### 4. Docker Desktop（可选）

**下载地址**: https://www.docker.com/products/docker-desktop/

**下载步骤**:
1. 访问上述地址
2. 点击 "Download for Windows"
3. 下载安装程序
4. 保存到: `offline/software/docker/`

**文件信息**:
- 文件名: `Docker Desktop Installer.exe`
- 大小: ~500MB
- **注意**: 需要Windows 10 Pro/Enterprise/Education版本（支持Hyper-V）

## 📋 下载检查清单

- [ ] JDK 17已下载到 `jdk/` 目录
- [ ] Maven已下载到 `maven/` 目录
- [ ] MySQL已下载到 `mysql/` 目录
- [ ] Docker Desktop已下载到 `docker/` 目录（可选）

## 💡 提示

1. **下载速度慢**: 可以使用下载工具（如IDM、迅雷等）加速下载
2. **需要登录**: MySQL下载可能需要Oracle账号，可以免费注册
3. **版本选择**: 建议下载LTS（长期支持）版本，更稳定
4. **文件完整性**: 下载后可以验证文件大小，确保下载完整

---

**最后更新**: 2024年12月

