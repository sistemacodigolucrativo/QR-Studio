# Changelog

## [Não lançado] — consolidação na main (04/12/2026)
- PR #20 mesclada preservando histórico; seis formatos, carteira e correções preventivas integrados. CI candidato aprovado, testes pós-merge e homologação física pendentes. Sem publicação.

## [Não lançado] — candidato de consolidação (04/12/2026)
- AUD-001 a AUD-007: consentimento, invalidação por geração, fullscreen, cooldown persistido, renovação Native, isolamento Debug e safe drawing. IDs, +1/+5 e funções QR preservados. PR #20 em draft, CI/regressão pendentes. [Progresso](docs/PROGRESSO-IMPLEMENTACOES.md).

## [Não lançado] — homologação funcional concluída (04/12/2026)

- Seis formatos demonstrados; introdução do Intersticial Premiado capturada, +5 Coins e persistência confirmados pelo responsável. Rewarded comum +1 preservado.
- CI 8/8 nos HEADs auditados; APK PROD 47320241445 aprovado, artifact 15833306373; 46/46 core idênticos.
- Pendentes testes negativos, regressões, conformidade, confirmação do prêmio remoto e consolidação autorizada. Não é lançamento público. [Mapa vigente](docs/PROGRESSO-IMPLEMENTACOES.md).

Os registros anteriores são históricos, inclusive recompensa inicial +1 do Intersticial Premiado e CI pendente.

## [Não lançado] — recompensas diferenciadas (04/12/2026)
- Rewarded comum +1 Coin; Intersticial Premiado +5 Coins, tela e confirmação sincronizadas, crédito atômico e testes. Configuração AdMob externa precisa de quantidade 5 e item Coin. Sem alteração da carteira persistente ou frequência. CI e homologação pendentes.

## [Não lançado] — Intersticial premiado (Beta), 04/12/2026
- Sexto formato opcional, introdução com recusa, alternância e cooldown compartilhados, exclusão de fullscreen, mesma carteira de 1 Coin por callback. Nativo demonstrado; saldo zero anterior e status bar pendentes de investigação. CI e homologação do novo formato pendentes. [Progresso](docs/PROGRESSO-IMPLEMENTACOES.md).

## [Não lançado] — Native avançado (04/12/2026)
- Novo slot NativeAdView/MediaView, tema e atribuição, consentimento e descarte, configuração opcional v1. Sem Coins. CI e homologação física pendentes. [Progresso](docs/PROGRESSO-IMPLEMENTACOES.md).

## [Não lançado] — 04/12/2026
- Banner consolidado em main após recuperação UMP e ajustes de navegação/contraste.
- Interstitial no botão Novo QR Code, três transições elegíveis, cooldown 120s; exibição e retorno confirmados.
- Rewarded opt-in, 1 Coin por callback, carteira persistente, saldo observado 3 Coins, proteção de duplicidade, débito futuro (sem cobrança de funções).
- Correção visual: saldo/controles/mensagens onBackground e 16dp extra antes do banner.
- App Open em retorno quente após 60s; 300s entre tentativas, separação 30s, cache e coordenação de formatos. Responsável aprovou funcionamento.
- Homologação em prodRelease assinado, oito workflows funcionais aprovados no ecossistema, novas etapas ainda em PRs abertas. Atualização documental da política de privacidade em branch; revisão de conformidade e distribuição pendentes.
- [Progresso completo e evidências](docs/PROGRESSO-IMPLEMENTACOES.md).

## [0.1.0] — 2026-11-20
- Estrutura Kotlin + Jetpack Compose independente e modular.
- MVVM, Koin, Room, Retrofit/OkHttp, temas semânticos e navegação tipada.
- Flavors dev/staging/prod e configuração centralizada.
- Automação de testes, qualidade, APK e AAB; assinatura release restrita a GitHub Secrets.
