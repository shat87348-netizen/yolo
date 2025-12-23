# 文档管理说明

本项目使用 **MkDocs** 作为文档管理工具，提供美观的文档浏览和管理界面。

## 📚 文档结构

所有文档文件位于 `docs/` 目录下，包括：

- **架构设计**: 系统架构、项目计划、项目总结
- **部署文档**: 部署指南、环境准备
- **使用文档**: API使用指南、用户操作手册
- **开发文档**: 开发指南
- **阶段总结**: 各阶段开发总结

## 🚀 使用方法

### 1. 安装文档工具

首次使用需要安装MkDocs：

```bash
./scripts/setup-docs.sh
```

### 2. 启动文档服务器

启动本地文档服务器，实时预览文档：

```bash
./scripts/start-docs.sh
```

然后访问：http://localhost:8000

### 3. 构建静态站点

构建静态HTML站点（用于部署）：

```bash
./scripts/build-docs.sh
```

构建输出在 `site/` 目录。

## 📝 添加新文档

1. 在 `docs/` 目录下创建新的Markdown文件
2. 在 `mkdocs.yml` 的 `nav` 部分添加导航项
3. 重启文档服务器查看效果

## 🎨 功能特性

- ✅ 美观的Material主题
- ✅ 支持搜索功能
- ✅ 响应式设计（支持移动端）
- ✅ 代码高亮
- ✅ 深色/浅色主题切换
- ✅ 自动生成导航
- ✅ Git修订日期显示

## 📖 更多信息

- MkDocs官方文档: https://www.mkdocs.org/
- Material主题文档: https://squidfunk.github.io/mkdocs-material/

