# Password Manager Android App

This is a password management application for the Android platform, designed to help users securely store and manage login information for various accounts as well as two-factor authentication codes (2FA).

## Features

- **Secure Storage**: Protects user's sensitive data using the DES encryption algorithm.
- **Biometric Authentication**: Supports fingerprint recognition for unlocking, enhancing both security and convenience.
- **Two-Factor Authentication Support**: Capable of generating time-based one-time passwords (TOTP), compatible with various services that support 2FA.
- **Data Persistence**: User data is persistently stored using the Room database, ensuring data is not lost.
- **Cross-Device Synchronization**: Provides import/export functionality for easy data migration across devices.
- **Clean Interface**: Designed with Material Design principles, offering an intuitive and user-friendly interface.

## Module Description

- **Ilivedata**: Encapsulates extended LiveData functionality, used for message passing and event bus implementation between components.
- **Util**: Contains a collection of utility classes, such as clipboard operations, file handling, logging, and thread management.
- **app**: The main application module, containing all UI components, business logic, and the database access layer.

## Technology Stack

- **Architecture Components**: Built using the MVVM architecture with ViewModel, LiveData, and Room Database.
- **Dependency Injection**: No third-party DI framework is used; objects are initialized using traditional methods.
- **Network Requests**: No network request-related code is involved in the current project.
- **Image Loading**: Uses Glide for image loading and caching.
- **UI Library**: Uses Jetpack Compose to implement modern declarative UI, replacing traditional XML layouts.

## Developer Guide

### Build Environment

- Android Studio Arctic Fox (2020.3.1) or higher
- Gradle plugin version 8.x
- JDK 11 or higher

### Third-Party Libraries

- [Jetpack Compose](https://developer.android.com/jetpack/compose): Modern declarative UI toolkit.
- [Glide](https://github.com/bumptech/glide): Used for image loading and caching.

### License

This project is licensed under the MIT License. Please refer to the LICENSE file for more details.

---

This project is hosted by [Gitee](https://gitee.com). Contributions and suggestions are welcome!