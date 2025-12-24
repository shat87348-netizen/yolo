# 软件下载状态

## ✅ 已自动下载

### 1. JDK 17 ✅
- **文件**: `software/jdk/OpenJDK17U-jdk_x64_windows_hotspot_17.0.13_11.msi`
- **大小**: 161MB
- **状态**: ✅ 已下载完成
- **来源**: GitHub Adoptium

### 2. Maven 3.9.9 ✅
- **文件**: `software/maven/apache-maven-3.9.9-bin.zip`
- **大小**: 8.8MB
- **状态**: ✅ 已下载完成
- **来源**: Apache Archive

## ⏳ 需要手动下载

### 3. MySQL 8.0 ⏳
- **下载地址**: https://dev.mysql.com/downloads/mysql/
- **文件**: `mysql-installer-community-8.0.x.x.msi`
- **保存位置**: `software/mysql/`
- **大小**: ~400MB
- **说明**: 需要Oracle账号登录（可免费注册）

**下载步骤**:
1. 访问 https://dev.mysql.com/downloads/mysql/
2. 选择 "Windows (x86, 64-bit)"
3. 选择 "MSI Installer"
4. 点击下载（可能需要登录）
5. 保存到 `offline/software/mysql/`

### 4. Docker Desktop ⏳
- **下载地址**: https://www.docker.com/products/docker-desktop/
- **文件**: `Docker Desktop Installer.exe`
- **保存位置**: `software/docker/`
- **大小**: ~500MB
- **说明**: 需要Windows 10 Pro/Enterprise/Education

**下载步骤**:
1. 访问 https://www.docker.com/products/docker-desktop/
2. 点击 "Download for Windows"
3. 下载安装程序
4. 保存到 `offline/software/docker/`

## 📊 下载进度

| 软件 | 状态 | 大小 | 位置 |
|------|------|------|------|
| JDK 17 | ✅ 已完成 | 161MB | `software/jdk/` |
| Maven 3.9.9 | ✅ 已完成 | 8.8MB | `software/maven/` |
| MySQL 8.0 | ⏳ 待下载 | ~400MB | `software/mysql/` |
| Docker Desktop | ⏳ 待下载 | ~500MB | `software/docker/` |

**已完成**: 2/4 (50%)
**总大小**: 已完成 170MB，待下载 ~900MB

## 🚀 快速下载脚本

运行以下脚本查看下载指南：

```bash
cd offline/scripts
./download-software.sh
```

或运行自动下载脚本（仅下载可自动下载的）：

```bash
cd offline/scripts
./download-software-auto.sh
```

## 📝 验证下载

下载完成后，验证文件：

```bash
# 检查JDK
ls -lh offline/software/jdk/*.msi

# 检查Maven
ls -lh offline/software/maven/*.zip

# 检查MySQL
ls -lh offline/software/mysql/*.msi

# 检查Docker
ls -lh offline/software/docker/*.exe
```

---

**最后更新**: 2024年12月23日

