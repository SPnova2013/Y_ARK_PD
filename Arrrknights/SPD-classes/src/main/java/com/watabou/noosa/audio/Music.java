/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2021 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.watabou.noosa.audio;

import com.badlogic.gdx.Gdx;
import com.watabou.noosa.Game;

public enum Music {
	
	INSTANCE;
	
	private com.badlogic.gdx.audio.Music player;
	private com.badlogic.gdx.audio.Music nextPlayer;
	
	private String lastPlayed;
	private String lastLoop;
	private String queuedLoop;
	private boolean looping;
	
	private boolean enabled = true;
	private float volume = 1f;
	
	public synchronized void play( String assetName, boolean looping ) {
		
		if (isPlaying() && lastLoop == null && queuedLoop == null
				&& lastPlayed != null && lastPlayed.equals( assetName )) {
			return;
		}
		
		stop();
		
		lastPlayed = assetName;
		lastLoop = null;
		queuedLoop = null;
		this.looping = looping;

		if (!enabled || assetName == null) {
			return;
		}
		
		try {
			player = Gdx.audio.newMusic(Gdx.files.internal(assetName));
			player.setLooping(looping);
			player.setVolume(volume);
			player.play();
		} catch (Exception e){
			Game.reportException(e);
			player = null;
		}
		
	}

	// 先播一遍 introAsset（不循环），播完瞬间无缝切入已预加载的 loopAsset 并无限循环
	public synchronized void play( String introAsset, String loopAsset ) {
		if (introAsset == null || introAsset.equals( loopAsset )) {
			play( loopAsset, true );
			return;
		}
		if (loopAsset == null) {
			play( introAsset, false );
			return;
		}

		if (isPlaying() && introAsset.equals( lastPlayed ) && loopAsset.equals( lastLoop )) {
			return;
		}

		stop();

		lastPlayed = introAsset;
		lastLoop = loopAsset;
		queuedLoop = null;
		this.looping = true;

		if (!enabled) {
			return;
		}

		try {
			final com.badlogic.gdx.audio.Music introRef = Gdx.audio.newMusic(Gdx.files.internal(introAsset));
			final com.badlogic.gdx.audio.Music loopRef = Gdx.audio.newMusic(Gdx.files.internal(loopAsset));

			introRef.setLooping(false);
			introRef.setVolume(volume);

			loopRef.setLooping(true);
			loopRef.setVolume(volume);

			player = introRef;
			nextPlayer = loopRef;

			introRef.setOnCompletionListener(new com.badlogic.gdx.audio.Music.OnCompletionListener() {
				@Override
				public void onCompletion(com.badlogic.gdx.audio.Music music) {
					synchronized (Music.this) {
						if (player != introRef || nextPlayer != loopRef || !enabled) {
							return;
						}
						introRef.dispose();
						player = loopRef;
						nextPlayer = null;
						player.setVolume(volume);
						if (queuedLoop != null) {
							String next = queuedLoop;
							queuedLoop = null;
							attachNextLoop(next);
						} else {
							player.setLooping(true);
						}
						player.play();
					}
				}
			});

			introRef.play();
		} catch (Exception e) {
			Game.reportException(e);
			stop();
		}
	}

	// 不打断当前循环，等本轮播完后自然切入 nextLoopAsset 并无限循环（适合 Boss 进二阶段）
	public synchronized void queueLoop( String nextLoopAsset ) {
		if (nextLoopAsset == null) {
			return;
		}
		if (isPlaying() && nextPlayer == null && queuedLoop == null
				&& nextLoopAsset.equals( lastPlayed )) {
			return;
		}
		if (nextLoopAsset.equals( queuedLoop )) {
			return;
		}
		if (!enabled) {
			lastPlayed = nextLoopAsset;
			lastLoop = null;
			queuedLoop = null;
			looping = true;
			return;
		}
		if (!isPlaying() || player == null) {
			play( nextLoopAsset, true );
			return;
		}
		// 如果当前还在播 intro（或已在等待切换），先排队，等第一循环播完后再接上
		if (nextPlayer != null) {
			queuedLoop = nextLoopAsset;
			return;
		}

		attachNextLoop( nextLoopAsset );
	}

	private void attachNextLoop( final String nextLoopAsset ) {
		try {
			final com.badlogic.gdx.audio.Music currentRef = player;
			final com.badlogic.gdx.audio.Music loopRef = Gdx.audio.newMusic(Gdx.files.internal(nextLoopAsset));

			loopRef.setLooping(true);
			loopRef.setVolume(volume);
			nextPlayer = loopRef;

			currentRef.setLooping(false);
			currentRef.setOnCompletionListener(new com.badlogic.gdx.audio.Music.OnCompletionListener() {
				@Override
				public void onCompletion(com.badlogic.gdx.audio.Music music) {
					synchronized (Music.this) {
						if (player != currentRef || nextPlayer != loopRef || !enabled) {
							return;
						}
						currentRef.dispose();
						player = loopRef;
						nextPlayer = null;
						lastPlayed = nextLoopAsset;
						lastLoop = null;
						looping = true;
						player.setVolume(volume);
						if (queuedLoop != null) {
							String next = queuedLoop;
							queuedLoop = null;
							attachNextLoop(next);
						} else {
							player.setLooping(true);
						}
						player.play();
					}
				}
			});
		} catch (Exception e) {
			Game.reportException(e);
		}
	}
	
	public synchronized void mute() {
		lastPlayed = null;
		lastLoop = null;
		queuedLoop = null;
		stop();
	}
	
	public synchronized void pause() {
		if (player != null) {
			player.pause();
		}
	}
	
	public synchronized void resume() {
		if (player != null) {
			player.play();
			player.setLooping(nextPlayer == null && queuedLoop == null && looping);
		}
	}
	
	public synchronized void stop() {
		queuedLoop = null;
		if (player != null) {
			player.setOnCompletionListener(null);
			player.stop();
			player.dispose();
			player = null;
		}
		if (nextPlayer != null) {
			nextPlayer.stop();
			nextPlayer.dispose();
			nextPlayer = null;
		}
	}
	
	public synchronized void volume( float value ) {
		volume = value;
		if (player != null) {
			player.setVolume( value );
		}
		if (nextPlayer != null) {
			nextPlayer.setVolume( value );
		}
	}
	
	public synchronized boolean isPlaying() {
		return player != null && player.isPlaying();
	}
	
	public synchronized void enable( boolean value ) {
		enabled = value;
		if (isPlaying() && !value) {
			stop();
		} else
		if (!isPlaying() && value) {
			if (lastLoop != null) {
				play( lastPlayed, lastLoop );
			} else {
				play( lastPlayed, looping );
			}
		}
	}
	
	public synchronized boolean isEnabled() {
		return enabled;
	}
	
}
