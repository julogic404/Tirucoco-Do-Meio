/*
 * Copyright 2026 JuLogic 404
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Tirucocô do Meio · Poop Outta Middle
 * Criado por JuLogic 404 · https://github.com/julogic404
 */

package com.julogic.tirucoco

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

class ObsCicloVida(
    private val app: AppTirucoco
) : DefaultLifecycleObserver {

    override fun onStart(owner: LifecycleOwner) {
        val prefs = GestorPreferencias(app)
        if (prefs.musicaAtiva()) {
            app.gestorMusica.play()
        }
    }

    override fun onStop(owner: LifecycleOwner) {
        app.gestorMusica.pause()
    }
}