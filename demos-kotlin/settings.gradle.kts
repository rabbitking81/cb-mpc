rootProject.name = "demos-kotlin"

include(":cb-mpc-kotlin")

// Examples
include(":examples:ecdsa-2pc")
include(":examples:ecdsa-mpc-with-backup")
include(":examples:zk")
include(":examples:agreerandom")
include(":examples:access-structure")

// Set project directories
project(":cb-mpc-kotlin").projectDir = file("cb-mpc-kotlin")
project(":examples:ecdsa-2pc").projectDir = file("examples/ecdsa-2pc")
project(":examples:ecdsa-mpc-with-backup").projectDir = file("examples/ecdsa-mpc-with-backup")
project(":examples:zk").projectDir = file("examples/zk")
project(":examples:agreerandom").projectDir = file("examples/agreerandom")
project(":examples:access-structure").projectDir = file("examples/access-structure")