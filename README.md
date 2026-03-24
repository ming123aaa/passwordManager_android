# 密码管理器 Android 应用

这是一个 Android 平台上的密码管理应用，旨在帮助用户安全地存储和管理各种账户的登录信息以及两步验证码（2FA）。

## 功能特点

- **安全存储**：使用 DES 加密算法保护用户的敏感数据。
- **生物识别认证**：支持指纹识别解锁，提升安全性与便捷性。
- **两步验证支持**：能够生成基于时间的一次性密码（TOTP），适用于各种支持 2FA 的服务。
- **数据持久化**：通过 Room 数据库持久化保存用户数据，确保数据不会丢失。
- **跨设备同步**：提供导入/导出功能，方便在不同设备间迁移数据。
- **简洁界面**：采用 Material Design 风格设计，界面直观易用。

## 模块说明

- **Ilivedata**：封装了 LiveData 的扩展功能，用于实现组件间的消息传递和事件总线。
- **Util**：包含大量实用工具类，如剪贴板操作、文件处理、日志记录、线程管理等。
- **app**：主应用程序模块，包含了所有 UI 组件、业务逻辑及数据库访问层。

## 技术栈

- **架构组件**：使用 ViewModel、LiveData 和 Room 数据库构建 MVVM 架构。
- **依赖注入**：未使用第三方 DI 框架，采用传统方式初始化对象。
- **网络请求**：当前项目中没有涉及网络请求相关代码。
- **图片加载**：使用 Glide 进行图片加载和缓存。
- **UI 库**：基于 QMUI 库实现部分 UI 组件。

## 开发者指南

### 构建环境

- Android Studio Arctic Fox (2020.3.1) 或更高版本
- Gradle 插件版本 8.x
- JDK 11 或更高版本

### 第三方库

- [Jetpack Compose](https://developer.android.com/jetpack/compose): Modern declarative UI toolkit.
- [Glide](https://github.com/bumptech/glide)：用于图片加载和缓存。

### 许可证

本项目遵循 MIT 许可证，请参阅 LICENSE 文件获取详细信息。

---

该项目由 [Gitee](https://gitee.com) 提供代码托管服务。欢迎贡献代码或提出建议！