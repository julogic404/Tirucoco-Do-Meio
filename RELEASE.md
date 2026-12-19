# Publicar uma versão assinada

## 1. Criar a keystore (uma vez; guarde-a em local seguro, sem ela não há atualizações)
```
keytool -genkeypair -v -keystore tirucoco-release.jks -alias tirucoco \
  -keyalg RSA -keysize 4096 -validity 36500
base64 -w0 tirucoco-release.jks      # macOS: base64 -i tirucoco-release.jks | tr -d '\n'
```

## 2. Segredos no GitHub (Settings > Secrets and variables > Actions)
| Segredo | Valor |
|---|---|
| `KEYSTORE_BASE64` | saída do comando base64 |
| `KEYSTORE_PASSWORD` | palavra-passe da keystore |
| `KEY_ALIAS` | `tirucoco` (o alias que escolheu) |
| `KEY_PASSWORD` | palavra-passe da chave |

## 3. Publicar
```
git tag v1.0.1 && git push origin v1.0.1
```
(ou Actions > Release assinado > Run workflow, indicando a versão). A versão e o `versionCode`
saem da tag: `1.2.3` -> `10203`.

O workflow compila, verifica a assinatura, cria o GitHub Release com `Tirucoco-X.Y.Z.apk`, `.aab`,
`.sha256` e um `tirucoco.json` pronto (com `apk_url` e `sha256`) para copiar para o
`julogic404.github.io/apps/remoto/tirucoco.json`. O `mapping.txt` do R8 fica só como artefacto privado.

## Build assinado local
Crie `keystore.properties` na raiz (já está no .gitignore):
```
storeFile=/caminho/tirucoco-release.jks
storePassword=...
keyAlias=tirucoco
keyPassword=...
```
`./gradlew assembleRelease -PappVersionName=1.0.1 -PappVersionCode=10001`
