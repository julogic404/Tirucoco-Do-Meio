# Política de segurança

## Versões com suporte

Só a **versão mais recente** publicada em [Releases](../../releases) recebe correções de segurança. Se usa uma versão mais antiga, atualize primeiro (Sobre → Verificar atualizações).

| Versão | Suporte |
|---|---|
| Última release | ✅ |
| Anteriores | ❌ |

## Como relatar uma vulnerabilidade

**Não abra uma issue pública** para problemas de segurança.

Use o relato privado do GitHub: no separador **Security** do repositório, escolha **Report a vulnerability**. Só os mantenedores veem o relato.

Inclua, se possível:

1. Uma descrição do problema e do impacto.
2. Os passos para o reproduzir.
3. A versão da app e a versão do Android.
4. Provas de conceito, registos ou capturas de ecrã.

Se não conseguir usar essa funcionalidade, abra uma issue pública **apenas** a pedir um contacto privado, sem detalhes técnicos, ou contacte [JuLogic 404](https://github.com/julogic404) pelo perfil do GitHub.

## O que esperar

Este é um projeto mantido por uma pessoa, por isso os prazos são indicativos:

- Confirmação de receção: em cerca de **7 dias**.
- Avaliação e primeira resposta sobre a gravidade: em cerca de **14 dias**.
- Correção: o mais depressa possível, conforme a gravidade. Quando houver correção, publica-se uma nova release e o problema é descrito no [`CHANGELOG.md`](CHANGELOG.md), com crédito a quem o encontrou (se quiser).

Pedimos que dê tempo para corrigir antes de divulgar publicamente.

## O que está no âmbito

Interessam-nos, em especial, problemas em:

- **Atualizações dentro da app**: download do APK, verificação do SHA-256 e da assinatura, instalação, e o ficheiro `tirucoco.json`.
- **Modo a dois por Bluetooth ou Wi-Fi Direct**: mensagens inesperadas, falhas de validação das jogadas recebidas, bloqueios ou fecho da app por dados malformados.
- **Permissões**: a app pede acesso à internet, instalação de pacotes, Bluetooth e Wi-Fi Direct. Qualquer uso fora desse propósito é um problema.
- **Segredos**: chaves, keystore ou palavras-passe expostas no repositório ou nos workflows.

Fora do âmbito: erros de jogabilidade sem impacto de segurança (use uma issue normal), problemas que exigem um telemóvel já comprometido (root) e ataques que dependam de engenharia social.

## Boas práticas para quem usa a app

- Descarregue o APK **só** de [Releases](../../releases) deste repositório ou pela própria app.
- Confira o SHA-256 do APK com o do ficheiro `.sha256` da release.
- Desconfie de cópias da app noutros sítios: não estão assinadas por nós.

## Para quem contribui

- **Nunca** envie a keystore (`.jks`), palavras-passe ou tokens. Os workflows usam os segredos do GitHub (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`).
- Se enviar um segredo por engano, avise de imediato: a chave tem de ser trocada, apagar o commit não chega.
