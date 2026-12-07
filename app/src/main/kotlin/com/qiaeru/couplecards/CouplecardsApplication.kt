package com.qiaeru.couplecards

import android.app.Application
import android.content.Context
import com.qiaeru.couplecards.deck.Card
import com.qiaeru.couplecards.deck.DeckLoader
import com.qiaeru.couplecards.state.PlayerStateRepository
import com.qiaeru.couplecards.state.playerStateDataStore

class AppContainer(context: Context) {

  // The deck never changes during a session, so it is parsed exactly once.
  val deck: List<Card> by lazy { DeckLoader(context).load() }

  val playerStateRepository: PlayerStateRepository by lazy {
    PlayerStateRepository(context.playerStateDataStore)
  }
}

class CouplecardsApplication : Application() {

  lateinit var container: AppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    container = AppContainer(this)
  }
}