# QR Studio — MVP 0.1.0

**Entrada documental vigente — 05/12/2026:** [Knowledge Handoff mestre](https://github.com/sistemacodigolucrativo/Universal-Build/blob/main/docs/KNOWLEDGE-HANDOFF/00-LEIA-PRIMEIRO.md) · [Prompt autônomo de retomada](https://github.com/sistemacodigolucrativo/Universal-Build/blob/main/docs/KNOWLEDGE-HANDOFF/09-PROMPT-DE-RETOMADA.md) · [Inventário cronológico](https://github.com/sistemacodigolucrativo/Universal-Build/blob/main/docs/KNOWLEDGE-HANDOFF/10-INVENTARIO-DOCUMENTAL.md). A main dos três projetos está consolidada; CI pós-merge confirmado. Este README e demais manuais são fontes complementares; registros antigos de branches/PRs devem ser interpretados conforme o pacote mestre, que conserva suas versões originais. Homologação física das correções, AAB assinado final e publicação permanecem separadas.

**Estado vigente (04/12/2026):** `main` consolidada pela [PR #20](https://github.com/sistemacodigolucrativo/QR-Studio/pull/20). Seis formatos live, carteira +1/+5 e AUD-001 a AUD-007 integrados. CI candidato aprovado; regressão física e AAB final pendentes. [Progresso vigente](docs/PROGRESSO-IMPLEMENTACOES.md). Os snapshots anteriores abaixo são históricos.

**Branch candidata vigente:** `integration/admob-final`. [PR consolidada #20](https://github.com/sistemacodigolucrativo/QR-Studio/pull/20), seis formatos e correções preventivas, 52/52 core sincronizados com Base. [APK PROD de regressão 47347891127](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47347891127); CI e homologação pendentes, main preservada. [Progresso](docs/PROGRESSO-IMPLEMENTACOES.md).

Aplicativo Android derivado do Kotlin Master Boilerplate. O núcleo compartilhado foi sincronizado nas branches de desenvolvimento (46/46 arquivos idênticos), preservando a identidade e as funções próprias do QR Studio.

**Estado vigente (04/12/2026):** [progresso, mapeamento e últimas implementações](docs/PROGRESSO-IMPLEMENTACOES.md). Main com banner consolidado; branch `implementation/admob-rewarded-interstitial` com os seis formatos demonstrados em PROD, incluindo Rewarded +1 e Intersticial Premiado +5 Coins, com persistência confirmada. Os cinco formatos posteriores ao banner aguardam consolidação autorizada. CI 8/8 no ecossistema antes desta atualização documental.

## Entrega inicial

- Geração de QR Code para links e textos, offline, com ZXing.
- Interface Kotlin e Jetpack Compose com ViewModel, Koin e arquitetura MVVM.
- Histórico local persistente com Room, com reabertura e exclusão.
- Compartilhamento de texto. A imagem do QR ainda não é exportada.
- Validação da entrada (máximo 1024 bytes UTF-8).
- Testes unitários da geração e teste instrumental inicial da interface.
- Identificador de publicação reservado: br.com.sistemacodigolucrativo.qrstudio.

## Próximos trabalhos

- Leitor de QR Code com CameraX/ML Kit e permissões apropriadas.
- Compartilhar/exportar imagem (FileProvider), favoritos, categorias, formatos Wi-Fi/VCard.
- Identidade visual e ícone próprios, testes reais e acessibilidade.
- Configuração de assinatura release com chave do proprietário, políticas e envio AAB à Play.
- Revisar consentimento AdMob/Google UMP, frequência, fechamento antecipado de Rewarded, ciclo de vida App Open, regressões dos seis formatos, recusa do Intersticial Premiado, divergência anterior de saldo, configuração de prêmio remota e políticas Play Store; consolidar mediante autorização.

Os recursos de câmera e exportação de imagem ainda não estão implementados. O QR Studio não limita a geração de QR Codes nem cobra Coins nesta etapa. A API de débito foi preparada para futuros resgates; 10 Coins por 10 gerações adicionais é exemplo de regra ainda não definida.

## AdMob e Universal Build

O módulo `:core:ads` usa SDK Next-Gen 1.7.0 e UMP 4.0.0. Na branch funcional `implementation/admob-rewarded-interstitial`, o JSON v1 está em modo live com seis formatos ativos; na main somente banner está ativo. A Base Kotlin permanece off. O console salva a configuração por branch, não atualiza automaticamente um APK instalado. As extensões App Open, Native e Rewarded Interstitial do painel estão em PRs empilhadas, não implantadas na main.

- Banner adaptativo no rodapé.
- Interstitial no botão Novo QR Code após resultado: três transições elegíveis e intervalo de 120s entre tentativas.
- Rewarded voluntário: 1 Coin por evento SDK; saldo acumulado local, persistente e visível. O Intersticial Premiado usa a mesma carteira para +5 Coins; os demais quatro formatos não concedem Coins.
- App Open: retorno quente após 60s em segundo plano, anúncio já carregado, intervalo 300s; 30s de separação dos anúncios em tela cheia e supressão do banner. Sem anúncio na primeira abertura a frio.
- Native Advanced: slot rolável após histórico, Publicidade, AdChoices, mídia e CTA, sem Coins.
- Rewarded Interstitial: introdução com Pular/Assistir, recompensa +5 após callback, alterna com intersticial comum e compartilha limite de três transições e 120s; recusa sem substituição.

[Contrato e limites](docs/ADMOB-NATIVO.md) · [Rastreabilidade](docs/PROGRESSO-IMPLEMENTACOES.md) · [Universal Build](https://github.com/sistemacodigolucrativo/Universal-Build/blob/implementation/admob-rewarded-interstitial/docs/CONSOLE-UX-ADMOB-PROGRESSO.md).

## Como testar

A pipeline executa validações de configuração, ktlint/detekt, testes unitários, lint, compilação de APK devDebug, APK prodRelease e AAB prodRelease sem assinatura; o gate disponibiliza debug e AAB unsigned. **Homologação física: sempre APK prodRelease assinado**, usando `release-apk` / `prod` na branch funcional, com aparelho registrado como teste no AdMob. Debug apenas CI/diagnóstico; AAB assinado apenas para futura distribuição. [Último APK PROD +5 Coins aprovado](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47320241445) (artifact 15833306373, expiração prevista 18/12/2026). Instale sobre versão compatível, sem limpar dados. Secrets próprios nunca incluídos no Git. Não há publicação Play comprovada.

O template fonte é: https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate
O painel de build é: https://sistemacodigolucrativo.github.io/Universal-Build/
