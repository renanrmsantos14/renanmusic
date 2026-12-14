package com.renan.renanmusic

import android.content.Context
import android.service.notification.NotificationListenerService

/**
 * Só existe para o Android liberar o acesso às sessões de mídia ativas (não lê notificações).
 * O acesso é sob demanda: fica desligado por padrão e o serviço se desconecta sozinho
 * enquanto a função não estiver em uso.
 */
class MediaListener : NotificationListenerService() {
    override fun onListenerConnected() {
        instance = this
        if (!MediaAccess.enabled(this)) requestUnbind()
    }

    override fun onListenerDisconnected() {
        if (instance === this) instance = null
    }

    companion object {
        @Volatile private var instance: MediaListener? = null

        /** Desconecta o serviço agora, se estiver conectado. */
        fun unbind() { instance?.requestUnbind() }
    }
}

/** Preferência "função de mídia ligada": desligada por padrão, só o usuário liga. */
object MediaAccess {
    private const val PREFS = "media_access"
    private const val KEY = "enabled"

    fun enabled(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY, false)

    fun set(ctx: Context, on: Boolean) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY, on).apply()
        if (!on) MediaListener.unbind()
    }
}
