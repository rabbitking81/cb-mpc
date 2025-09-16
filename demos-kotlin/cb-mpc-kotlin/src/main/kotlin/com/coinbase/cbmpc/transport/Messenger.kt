package com.coinbase.cbmpc.transport

import kotlinx.coroutines.channels.Channel
import java.io.Closeable
import java.util.concurrent.ConcurrentHashMap

/**
 * Abstract base class for MPC party communication
 */
abstract class Messenger : Closeable {
    internal var nativeRef: Long = 0
        protected set

    /**
     * Send a message to a specific party
     */
    abstract suspend fun send(recipient: String, message: ByteArray)

    /**
     * Receive a message from any party
     */
    abstract suspend fun receive(): Message

    /**
     * Receive a message from a specific party
     */
    abstract suspend fun receiveFrom(sender: String): Message

    /**
     * Check if there are any pending messages
     */
    abstract fun hasPendingMessages(): Boolean

    /**
     * Get the party name this messenger represents
     */
    abstract fun getPartyName(): String

    /**
     * Get all known party names
     */
    abstract fun getAllPartyNames(): Set<String>
}

/**
 * A message in the MPC protocol
 */
data class Message(
    val sender: String,
    val recipient: String,
    val content: ByteArray,
    val timestamp: Long = System.currentTimeMillis()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Message) return false
        return sender == other.sender &&
                recipient == other.recipient &&
                content.contentEquals(other.content) &&
                timestamp == other.timestamp
    }

    override fun hashCode(): Int {
        var result = sender.hashCode()
        result = 31 * result + recipient.hashCode()
        result = 31 * result + content.contentHashCode()
        result = 31 * result + timestamp.hashCode()
        return result
    }

    override fun toString(): String {
        return "Message(from=$sender, to=$recipient, size=${content.size}, time=$timestamp)"
    }
}

/**
 * In-memory mock network for testing and demonstrations
 */
class MockNetwork private constructor() {
    private val messengers = mutableListOf<MockMessenger>()
    private val messageQueues = ConcurrentHashMap<Pair<String, String>, Channel<ByteArray>>()

    /**
     * Create a mock messenger for a party
     */
    internal fun createMessenger(partyName: String, allParties: List<String>): MockMessenger {
        val messenger = MockMessenger(partyName, allParties, this)
        messengers.add(messenger)

        // Initialize message channels
        for (other in allParties) {
            if (other != partyName) {
                val key = Pair(other, partyName) // from other to partyName
                messageQueues.computeIfAbsent(key) { Channel(Channel.UNLIMITED) }
            }
        }

        return messenger
    }

    /**
     * Send a message between parties
     */
    internal suspend fun sendMessage(sender: String, recipient: String, content: ByteArray) {
        val key = Pair(sender, recipient)
        val channel = messageQueues[key]
            ?: throw IllegalStateException("No channel from $sender to $recipient")
        channel.send(content)
    }

    /**
     * Receive a message for a party from any sender
     */
    internal suspend fun receiveMessage(recipient: String): Message {
        // Find the first available message from any sender
        val availableChannels = messageQueues.filterKeys { it.second == recipient }

        // Use select to wait for the first available message
        for ((key, channel) in availableChannels) {
            val result = channel.tryReceive()
            if (result.isSuccess) {
                val content = result.getOrThrow()
                return Message(key.first, recipient, content)
            }
        }

        // If no immediate message, wait on all channels
        // For simplicity, just check the first channel with data
        for ((key, channel) in availableChannels) {
            if (!channel.isEmpty) {
                val content = channel.receive()
                return Message(key.first, recipient, content)
            }
        }

        // Wait for any message
        val firstChannel = availableChannels.values.firstOrNull()
            ?: throw IllegalStateException("No channels available for $recipient")

        val content = firstChannel.receive()
        val sender = availableChannels.keys.first { availableChannels[it] === firstChannel }.first
        return Message(sender, recipient, content)
    }

    /**
     * Receive a message for a party from a specific sender
     */
    internal suspend fun receiveMessageFrom(sender: String, recipient: String): Message {
        val key = Pair(sender, recipient)
        val channel = messageQueues[key]
            ?: throw IllegalStateException("No channel from $sender to $recipient")

        val content = channel.receive()
        return Message(sender, recipient, content)
    }

    /**
     * Check if there are pending messages for a party
     */
    internal fun hasPendingMessages(recipient: String): Boolean {
        return messageQueues.filterKeys { it.second == recipient }
            .values.any { !it.isEmpty }
    }

    /**
     * Close the network and clean up resources
     */
    fun close() {
        messengers.forEach { it.close() }
        messageQueues.values.forEach { it.close() }
        messengers.clear()
        messageQueues.clear()
    }

    companion object {
        /**
         * Create a mock network with the specified number of parties
         */
        fun create(partyCount: Int): List<MockMessenger> {
            require(partyCount >= 2) { "Need at least 2 parties" }

            val network = MockNetwork()
            val partyNames = (0 until partyCount).map { "party_$it" }

            return partyNames.map { partyName ->
                network.createMessenger(partyName, partyNames)
            }
        }

        /**
         * Create a mock network with custom party names
         */
        fun create(partyNames: List<String>): List<MockMessenger> {
            require(partyNames.size >= 2) { "Need at least 2 parties" }
            require(partyNames.distinct().size == partyNames.size) { "Party names must be unique" }

            val network = MockNetwork()
            return partyNames.map { partyName ->
                network.createMessenger(partyName, partyNames)
            }
        }
    }
}

/**
 * Mock messenger implementation for testing
 */
class MockMessenger internal constructor(
    private val partyName: String,
    private val allParties: List<String>,
    private val network: MockNetwork
) : Messenger() {

    private var closed = false

    override fun close() {
        closed = false
    }

    private fun ensureNotClosed() {
        if (closed) {
            throw IllegalStateException("MockMessenger has been closed")
        }
    }

    override suspend fun send(recipient: String, message: ByteArray) {
        ensureNotClosed()
        require(recipient in allParties) { "Unknown recipient: $recipient" }
        require(recipient != partyName) { "Cannot send message to self" }

        network.sendMessage(partyName, recipient, message)
    }

    override suspend fun receive(): Message {
        ensureNotClosed()
        return network.receiveMessage(partyName)
    }

    override suspend fun receiveFrom(sender: String): Message {
        ensureNotClosed()
        require(sender in allParties) { "Unknown sender: $sender" }
        require(sender != partyName) { "Cannot receive message from self" }

        return network.receiveMessageFrom(sender, partyName)
    }

    override fun hasPendingMessages(): Boolean {
        ensureNotClosed()
        return network.hasPendingMessages(partyName)
    }

    override fun getPartyName(): String = partyName

    override fun getAllPartyNames(): Set<String> = allParties.toSet()

    override fun toString(): String = "MockMessenger($partyName)"
}