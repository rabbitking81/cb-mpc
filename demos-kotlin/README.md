# CB-MPC Kotlin Demos

This directory contains Kotlin implementations of the CB-MPC library examples, providing a complete port of the Go demos with JNI bindings to the underlying C++ library.

## Structure

- **cb-mpc-kotlin/**: Main Kotlin wrapper library with JNI bindings
  - `src/main/kotlin/`: Kotlin API implementation
  - `src/main/cpp/`: JNI native code
  - `src/test/kotlin/`: Unit tests

- **examples/**: Kotlin example applications
  - `ecdsa-2pc/`: Two-party ECDSA key generation and signing
  - `ecdsa-mpc-with-backup/`: Multi-party ECDSA with verifiable backup
  - `zk/`: Zero-knowledge proof demonstrations
  - `agreerandom/`: Secure random value agreement
  - `access-structure/`: Access structure control examples

## Prerequisites

- JDK 17 or higher
- CMake 3.16+
- C++17 compatible compiler
- CB-MPC C++ library installed (`make install` from project root)

## Building

```bash
# Build the JNI library
cd cb-mpc-kotlin
gradle build

# Run examples
cd examples/ecdsa-2pc
gradle run
```

## Key Features

- **Type Safety**: Leverages Kotlin's strong type system
- **Null Safety**: Prevents null pointer exceptions
- **Coroutines**: Elegant asynchronous programming
- **Resource Management**: Automatic cleanup with `use` blocks
- **Interoperability**: Seamless integration with Java ecosystem