package com.coinbase.cbmpc.examples.accessstructure

import com.coinbase.cbmpc.curve.Curve
import com.coinbase.cbmpc.native.MPCNative

fun main() {
    println("\n=== CB-MPC Access Structure Kotlin Example ===")

    // Use secp256k1 curve
    Curve.secp256k1().use { curve ->
        println("Using curve: ${curve.getName()}")

        // Test threshold access structures
        testThresholdAccessStructure()

        // Test complex access structures
        testComplexAccessStructure()

        println("\n🎉 Access Structure Kotlin example completed successfully!")
    }
}

/**
 * Test simple threshold access structures (t-of-n)
 */
fun testThresholdAccessStructure() {
    println("\n## Testing Threshold Access Structures")

    // Test 2-of-3 threshold
    val threshold = 2
    val partyCount = 3

    val accessStructRef = MPCNative.createAccessStructure(threshold, partyCount)
    if (accessStructRef == 0L) {
        println("❌ Failed to create access structure")
        return
    }

    try {
        println("Created ${threshold}-of-${partyCount} threshold access structure")

        // Test qualified sets (should pass)
        val qualifiedSets = listOf(
            intArrayOf(0, 1),      // parties 0 and 1
            intArrayOf(0, 2),      // parties 0 and 2
            intArrayOf(1, 2),      // parties 1 and 2
            intArrayOf(0, 1, 2)    // all parties
        )

        for (set in qualifiedSets) {
            val isQualified = MPCNative.accessStructureIsQualified(accessStructRef, set)
            if (isQualified) {
                println("✅ Set ${set.contentToString()} is qualified")
            } else {
                println("❌ Set ${set.contentToString()} should be qualified but isn't")
            }
        }

        // Test unqualified sets (should fail)
        val unqualifiedSets = listOf(
            intArrayOf(0),         // only party 0
            intArrayOf(1),         // only party 1
            intArrayOf(2),         // only party 2
            intArrayOf()           // empty set
        )

        for (set in unqualifiedSets) {
            val isQualified = MPCNative.accessStructureIsQualified(accessStructRef, set)
            if (!isQualified) {
                println("✅ Set ${set.contentToString()} correctly identified as unqualified")
            } else {
                println("❌ Set ${set.contentToString()} should be unqualified but is qualified")
            }
        }

    } finally {
        MPCNative.freeAccessStructure(accessStructRef)
    }
}

/**
 * Test more complex access structures
 */
fun testComplexAccessStructure() {
    println("\n## Testing Complex Access Structures")

    // Test different threshold configurations
    val configurations = listOf(
        Pair(1, 1),  // 1-of-1 (trivial)
        Pair(1, 3),  // 1-of-3 (any single party)
        Pair(3, 3),  // 3-of-3 (all parties required)
        Pair(3, 5),  // 3-of-5
        Pair(2, 4)   // 2-of-4
    )

    for ((threshold, partyCount) in configurations) {
        println("\n### Testing ${threshold}-of-${partyCount} access structure")

        val accessStructRef = MPCNative.createAccessStructure(threshold, partyCount)
        if (accessStructRef == 0L) {
            println("❌ Failed to create access structure")
            continue
        }

        try {
            // Test all possible combinations
            testAllCombinations(accessStructRef, threshold, partyCount)

        } finally {
            MPCNative.freeAccessStructure(accessStructRef)
        }
    }
}

/**
 * Test all possible party combinations for a given access structure
 */
fun testAllCombinations(accessStructRef: Long, threshold: Int, partyCount: Int) {
    val parties = (0 until partyCount).toList()

    // Test all possible subsets
    for (size in 0..partyCount) {
        val combinations = generateCombinations(parties, size)

        for (combination in combinations) {
            val isQualified = MPCNative.accessStructureIsQualified(accessStructRef, combination)
            val shouldBeQualified = combination.size >= threshold

            if (isQualified == shouldBeQualified) {
                val status = if (isQualified) "qualified" else "unqualified"
                println("  ✅ Set ${combination.contentToString()} correctly identified as $status")
            } else {
                val expected = if (shouldBeQualified) "qualified" else "unqualified"
                val actual = if (isQualified) "qualified" else "unqualified"
                println("  ❌ Set ${combination.contentToString()} expected $expected but got $actual")
            }
        }
    }
}

/**
 * Generate all combinations of a given size from a list
 */
fun generateCombinations(items: List<Int>, size: Int): List<IntArray> {
    if (size == 0) return listOf(intArrayOf())
    if (size > items.size) return emptyList()

    val result = mutableListOf<IntArray>()

    fun backtrack(start: Int, currentCombination: MutableList<Int>) {
        if (currentCombination.size == size) {
            result.add(currentCombination.toIntArray())
            return
        }

        for (i in start until items.size) {
            currentCombination.add(items[i])
            backtrack(i + 1, currentCombination)
            currentCombination.removeAt(currentCombination.size - 1)
        }
    }

    backtrack(0, mutableListOf())
    return result
}