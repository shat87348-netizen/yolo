# 📚 文档管理工具使用指南

## 简介

项目使用 **MkDocs** + **Material主题** 作为文档管理工具，提供美观、易用的文档浏览和管理界面。

## ✨ 功能特性

- 🎨 **美观的Material主题** - 现代化的UI设计
- 🔍 **全文搜索** - 快速查找文档内容
- 📱 **响应式设计** - 支持PC和移动端
- 🌓 **深色/浅色主题** - 可切换的主题模式
- 📝 **代码高亮** - 支持多种编程语言
- 🗂️ **自动导航** - 根据目录结构自动生成导航
- 📅 **修订日期** - 显示文档最后更新时间

## 🚀 快速开始

### 1. 安装文档工具（首次使用）

```bash
./scripts/setup-docs.sh
```

这会安装以下工具：
- MkDocs（文档生成器）
- Material主题（UI主题）
- 相关插件和扩展

### 2. 启动文档服务器

```bash
./scripts/start-docs.sh
```

启动后访问：**http://localhost:8000**

文档服务器支持：
- ✅ 实时预览（修改文档后自动刷新）
- ✅ 热重载（无需手动刷新）
- ✅ 本地访问（127.0.0.1:8000）

### 3. 构建静态站点（可选）

如果需要部署到静态网站托管服务：

```bash
./scripts/build-docs.sh
```

构建输出在 `site/` 目录，可以部署到：
- GitHub Pages
- Netlify
- Vercel
- 或其他静态网站托管服务

## 📁 文档结构

文档文件位于 `docs/` 目录：

```
docs/
├── index.md                    # 文档首页
├── architecture.md             # 系统架构
├── project-plan.md             # 项目计划
├── project-summary.md          # 项目总结
├── deployment-guide.md         # 部署指南
├── api-guide.md                # API使用指南
├── user-manual.md              # 用户操作手册
├── development-guide.md        # 开发指南
└── phase*.md                   # 各阶段总结
```

导航结构在 `mkdocs.yml` 中配置。

## 📝 添加新文档

### 步骤1：创建Markdown文件

在 `docs/` 目录下创建新的 `.md` 文件：

```bash
docs/new-document.md
```

### 步骤2：添加到导航

编辑 `mkdocs.yml`，在 `nav` 部分添加：

```yaml
nav:
  - 首页: index.md
  - 新文档: new-document.md  # 添加这一行
```

### 步骤3：重启服务器

文档服务器会自动检测文件变化，但建议重启以确保导航更新：

1. 按 `Ctrl+C` 停止服务器
2. 运行 `./scripts/start-docs.sh` 重新启动

## 🎨 配置说明

主要配置文件：`mkdocs.yml`

### 主题配置

当前使用Material主题，支持：
- 浅色/深色模式切换
- 自定义颜色方案
- 多种UI特性

### 插件配置

已启用插件：
- **search** - 全文搜索
- **git-revision-date-localized** - 显示文档修订日期

### Markdown扩展

支持多种Markdown扩展：
- 代码高亮
- 表格
- 任务列表
- 警告框
- 详情折叠
- 标签页

## 🛠️ 常用命令

### 查看MkDocs版本
```bash
python3 -m mkdocs --version
```

### 验证配置
```bash
python3 -m mkdocs build --strict
```

### 构建并部署到GitHub Pages
```bash
python3 -m mkdocs gh-deploy
```

## 📖 更多资源

- **MkDocs官方文档**: https://www.mkdocs.org/
- **Material主题文档**: https://squidfunk.github.io/mkdocs-material/
- **Markdown语法**: https://www.markdownguide.org/

## ⚠️ 注意事项

1. **Python版本**: 需要Python 3.8+
2. **端口占用**: 默认使用8000端口，如果被占用会自动选择其他端口
3. **Git集成**: Git修订日期插件需要Git仓库，如果不在Git仓库中会使用构建日期
4. **文件路径**: 所有文档路径相对于 `docs/` 目录

## 🐛 故障排除

### 问题1：MkDocs命令找不到

**解决**: 使用 `python3 -m mkdocs` 而不是 `mkdocs`

### 问题2：端口被占用

**解决**: 修改 `scripts/start-docs.sh` 中的端口号，或使用：
```bash
python3 -m mkdocs serve --dev-addr=127.0.0.1:8001
```

### 问题3：主题样式异常

**解决**: 重新安装依赖：
```bash
pip3 install -r requirements-docs.txt --upgrade
```

---

**最后更新**: 2024年12月

