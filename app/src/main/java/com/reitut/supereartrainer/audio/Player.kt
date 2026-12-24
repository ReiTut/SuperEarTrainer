package com.reitut.supereartrainer.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import com.reitut.supereartrainer.exercises.Note
import java.util.concurrent.ConcurrentHashMap

class Player(private val context: Context) {
    private val samples = ConcurrentHashMap<String, ShortArray>()
    private val audio = context.getSystemService(AudioManager::class.java)
    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
    private val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT).setAudioAttributes(attributes)
        .setOnAudioFocusChangeListener { if (it < 0) stop() }.build()
    private var track: AudioTrack? = null

    fun prepare(notes: List<Note>, instrument: Instrument) = render(notes) { midi ->
        samples.getOrPut("${instrument.folder}/$midi.wav") {
            decodeWav(context.assets.open("${instrument.folder}/$midi.wav").use { it.readBytes() })
        }
    }

    @Synchronized
    fun play(pcm: ShortArray) {
        track?.release() // not stop(): giving up the focus here would start the other app's music for a moment
        audio.requestAudioFocus(focus)
        val format = AudioFormat.Builder().setSampleRate(SAMPLE_RATE)
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()
        track = AudioTrack.Builder().setAudioAttributes(attributes).setAudioFormat(format)
            .setTransferMode(AudioTrack.MODE_STATIC).setBufferSizeInBytes(pcm.size * 2).build()
            .apply { write(pcm, 0, pcm.size); play() }
    }

    @Synchronized
    fun stop() {
        track?.release()
        track = null
        audio.abandonAudioFocusRequest(focus)
    }
}
