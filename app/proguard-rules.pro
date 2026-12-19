# Copyright 2026 JuLogic 404
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#     http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#
# Tirucocô do Meio · Poop Outta Middle
# Criado por JuLogic 404 · https://github.com/julogic404

# Regras de release (R8). O resto vem de proguard-android-optimize.txt e das bibliotecas.

# Stack traces legíveis com o mapping.txt (guardado como artefacto privado no CI)
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Ofuscação mais agressiva dos pacotes da app
-repackageclasses ''
-allowaccessmodification

# Sem logs verbosos em produção (avisos e erros mantêm-se)
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# Enums usados por nome (ModoJogo.valueOf, Dificuldade.values)
-keepclassmembers enum com.julogic.tirucoco.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
