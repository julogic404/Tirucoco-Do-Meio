# Tirucocô do Meio · Poop Outta Middle

> O clássico jogo de rua de alinhar três peças, antes riscado no chão, agora na palma da mão.
<img width="1254" height="1254" alt="1001323367" src="https://github.com/user-attachments/assets/a0871472-01a7-4179-90db-82b190c1d2ab" />
**Tirucocô do Meio** (em inglês, **Poop Outta Middle**) é um jogo de tabuleiro para Android, feito em Kotlin, que recria um clássico da infância: cada jogador tem três peças e ganha quem as conseguir alinhar primeiro. Joga-se contra o computador, a dois no mesmo telemóvel ou a dois em telemóveis diferentes, sem precisar de internet.

Feito por [JuLogic 404](https://github.com/julogic404).

---

## Como jogar

O tabuleiro tem 9 casas (3 × 3). Cada jogador começa com **3 peças**, uma de cada lado, e joga à vez.

1. **Mova uma peça por turno**, para uma casa **livre e vizinha** (na horizontal, na vertical ou, a partir do meio, na diagonal).
2. **O objetivo é alinhar as suas três peças** numa linha que passe pelo **centro** do tabuleiro. É daí que vem o nome do jogo.
3. As linhas que valem são quatro:

| Linha | Exemplo |
|:--:|:--|
| `—` | as três peças na fila do meio |
| `\|` | as três peças na coluna do meio |
| `\` | diagonal de cima à esquerda para baixo à direita |
| `/` | diagonal de cima à direita para baixo à esquerda |

4. Quem alinhar primeiro **vence a partida**.
5. Na partida seguinte, **quem começa é o vencedor da anterior**. Depois de um empate, a vez de começar alterna.
6. Se a mesma posição se repetir 3 vezes, ou se passarem 60 jogadas sem vencedor, a partida termina **empatada**.

**Dica:** quem controla o centro controla o jogo. Todas as linhas vencedoras passam por ele, e é a casa a partir da qual se chega a qualquer outra.

---

## O que tem

### Modos de jogo
- **Contra o computador**, com 4 níveis de dificuldade: Fácil, Normal, Difícil e Mestre.
- **2 jogadores no mesmo dispositivo.**
- **2 jogadores, cada um no seu telemóvel**, por **Bluetooth** ou **Wi-Fi Direct**. Funciona offline.

### Progressão
- **Níveis e XP**: cada partida rende experiência e sobe o seu nível.
- **Conquistas** que se desbloqueiam à medida que joga e vence.
- **Missões diárias e semanais** (3 de cada), que mudam todos os dias e todas as semanas.

### Personalização
- **Skins de peças** diferentes para si e para o computador.
- **10 estilos de tabuleiro** e **10 fundos de ecrã**. O fundo **Auto** acompanha o tabuleiro escolhido.
- **Câmara ajustável**: inclinação e zoom do tabuleiro, com atalhos "De cima", "Inclinada" e "Baixa".
- Efeitos sonoros e música de fundo, que se ligam e desligam nas Definições.
- **Português e inglês**, mudando nas Definições da app ou, no Android 13 ou superior, nas definições do sistema (Apps → idioma). O nome da app na lista de apps acompanha o idioma escolhido.

### Atualizações dentro da app
- A app verifica sozinha se há uma versão nova ao abrir o ecrã inicial.
- Em **Sobre → Verificar atualizações** pode verificar quando quiser.
- O APK é descarregado dentro da app e só é instalado se o **SHA-256** e a **assinatura** coincidirem com os da versão que já tem instalada.

---

## Instalar

1. Abra a página de [**Releases**](../../releases) e descarregue o ficheiro `Tirucoco-X.Y.Z.apk` mais recente.
2. Abra o ficheiro no telemóvel. Se o Android pedir, permita a instalação de **fontes desconhecidas** para o seu navegador ou gestor de ficheiros.
3. Depois da primeira instalação, as atualizações podem ser feitas pela própria app.

**Requisitos:** Android 5.0 (API 21) ou superior. Para jogar a dois em dispositivos diferentes, Bluetooth ou Wi-Fi Direct nos dois telemóveis.

---

## Para quem quer compilar

- Linguagem: Kotlin, com views nativas (sem Compose).
- `minSdk 21` · `targetSdk 34` · `compileSdk 36` · Java 17.
- Build de debug: `./gradlew assembleDebug`
- Release assinado: veja o [`RELEASE.md`](RELEASE.md), que explica como criar a keystore, configurar os segredos no GitHub e publicar uma versão com uma tag (`git tag v1.0.1 && git push origin v1.0.1`).

### Estrutura (resumo)

| Ficheiro | O que faz |
|---|---|
| `MotorJogo.kt`, `JogadorCPU.kt`, `ResolvedorTirucoco.kt` | regras do jogo e inteligência do computador |
| `AtividadeJogo.kt`, `VistaTabuleiro.kt` | ecrã de jogo e desenho do tabuleiro |
| `Rede.kt`, `AtividadeOnline.kt` | multijogador por Bluetooth e Wi-Fi Direct |
| `Progressao.kt`, `Missoes.kt`, `GestorConquistas.kt` | níveis, missões e conquistas |
| `GestorAtualizacoes.kt`, `DialogAtualizacao.kt` | verificação, download e instalação de atualizações |

---

## Licença

Código sob licença [Apache 2.0](http://www.apache.org/licenses/LICENSE-2.0) (cabeçalho dos workflows). © 2026 JuLogic 404.

---

# English

**Poop Outta Middle** (*Tirucocô do Meio* in Portuguese) is an Android board game that brings back a classic street game: each player has three pieces, and the first one to line them up wins.

**How to play.** The board is a 3 × 3 grid. Each player starts with 3 pieces and plays in turns. Move one piece per turn to a free neighbouring square. You win by lining up your three pieces on a line that goes through the **centre**: `—`, `|`, `\` or `/`. The winner of a match plays first in the next one. If the same position repeats 3 times, or 60 moves pass with no winner, it's a draw.

**Features.**
- Play against the computer (Easy, Normal, Hard, Master), two players on one device, or two players on separate phones over Bluetooth or Wi-Fi Direct, with no internet needed.
- Levels and XP, achievements, and daily and weekly missions.
- Piece skins, 10 board styles, 10 backgrounds (including **Auto**, which matches the board) and an adjustable camera.
- Portuguese and English.
- In-app updates: automatic check on launch, plus **About → Check for updates**. Downloads are verified by SHA-256 and signature before installing.

**Install.** Download the latest `Tirucoco-X.Y.Z.apk` from [Releases](../../releases) and open it on an Android 5.0+ device. Allow installs from unknown sources if prompted.
