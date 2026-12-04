package br.com.universalbuild.core.ads

/** Main-thread ownership of a single loaded resource, including late delivery after disposal. */
internal class NativeAdLease<T : Any>(
    private val publish: (T?) -> Unit,
    private val destroy: (T) -> Unit
) {
    private var current: T? = null
    private var closed = false

    fun accept(value: T) {
        if (closed || current != null) {
            if (current !== value) destroy(value)
            return
        }
        current = value
        publish(value)
    }

    fun close() {
        if (closed) return
        closed = true
        val value = current
        current = null
        publish(null)
        value?.let(destroy)
    }
}
