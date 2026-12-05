# Progresso e últimas implementações — ecossistema Universal Build / Base Kotlin / QR Studio

## Atualização de continuidade — 05/12/2026

**Entrada documental vigente — 05/12/2026:** consulte o [Knowledge Handoff mestre](https://github.com/sistemacodigolucrativo/Universal-Build/blob/main/docs/KNOWLEDGE-HANDOFF/00-LEIA-PRIMEIRO.md) e o [prompt autônomo de retomada](https://github.com/sistemacodigolucrativo/Universal-Build/blob/main/docs/KNOWLEDGE-HANDOFF/09-PROMPT-DE-RETOMADA.md). O pacote reúne U/K/Q, requisitos, decisões, backlog, arquitetura, cronologia e evidências; as três main foram consolidadas em 04/12, e os checks pós-merge foram confirmados success em 05/12. As seções antigas deste documento são preservadas como referência histórica; em caso de conflito use o pacote, o código e o estado real do GitHub. Não confundir CI/merge com homologação física ou deploy.

Estado comprovado antes dos commits desta auditoria: cinco gates funcionais pós-merge (K 47390751820/47390752362; Q 47390768522/47390769291; U 47390784889) e três gates de HEAD documental (K 47391172219, Q 47391228954, U 47391302323) concluídos com success. 52/52 blobs core iguais entre K/Q; 13 PRs originais incorporadas, não repetir merges. O último APK PROD de regressão run 47347891127 concluiu success; homologação física das correções, configuração AdMob remota, AAB assinado final, versão Pages e Play ainda pendentes. A documentação mestre contém 36 fontes de origem (34 .md + 2 LICENSE), 209 ocorrências de revisão por caminho, 223 commits históricos da main e 73 branches mapeadas. Consultar 07/10/11/12 para limites, evidências e ordem cronológica. Alterações desta auditoria exclusivamente documentais, sem publicação externa; CI automático dos novos commits pode ser executado pelo GitHub.

---

## Estado vigente — consolidação nas três main (04/12/2026)

Integração expressamente autorizada pelo responsável. Três PRs consolidadas mescladas por merge commit, com histórico integral preservado. Árvores dos merges idênticas às candidatas aprovadas; 52/52 blobs de core/ iguais entre Base e QR. Os registros de candidatos/PRs abertas abaixo são históricos.

| Projeto | PR consolidada | Merge commit | Candidato com CI aprovado |
|---|---|---|---|
| Base Kotlin | [#19](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/pull/19) | fb4aff99d0668bbef0b8b50b65858460945fdf5f | 9b4615fe9e88a439425a4249ae44fc254c81536c |
| QR Studio | [#20](https://github.com/sistemacodigolucrativo/QR-Studio/pull/20) | 62a35b9c00d0159788e5c45f2cca6b083337bb59 | 9d079e21bdc1f1d1c68201a956c7c8491faccb30 |
| Universal Build | [#18](https://github.com/sistemacodigolucrativo/Universal-Build/pull/18) | db88420438d8eed8c46d944163ebbb5d3e2fdd6d | 681fc8ceaa649957ea6baed5f4172dff0dbc688c |

**Fonte definitiva de desenvolvimento: main dos três repositórios.** Base off, QR live com seis formatos; carteira única +1/+5 e AUD-001 a AUD-007 incorporados. Universal Build suporta os seis formatos; deploy Pages agora somente manual na main. Nenhuma publicação Pages/Play autorizada ou disparada nesta operação. As branches anteriores permanecem disponíveis; 13 PRs originais tiveram seus HEADs confirmados como ancestrais da main, três foram reconhecidas como merged pelo GitHub (Base #14, QR #15, Universal #15) e dez foram encerradas como substituídas (Base #15–#18, QR #16–#19, Universal #16–#17), sem merges adicionais. PRs antigas QR #8/#13, Dependabot e demais PRs fora do escopo não alteradas.

CI dos candidatos: cinco execuções concluídas com success (Base [47348459773](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/actions/runs/47348459773), [47348460348](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/actions/runs/47348460348); QR [47348481168](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47348481168), [47348481962](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47348481962); Universal [47348321188](https://github.com/sistemacodigolucrativo/Universal-Build/actions/runs/47348321188)). CI pós-merge iniciado (Base 47390751820/47390752362, QR 47390768522/47390769291, Universal 47390784889), conclusão a consultar. APK PROD assinado de regressão [47347891127](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47347891127), artifact 15848526601, compilado com sucesso; fonte anterior apenas ao ajuste de formatação do runtime. Homologação física das correções ainda não confirmada, AAB assinado final e conformidade AdMob/Play pendentes. Não confundir merge/CI com aprovação de publicação. Não apagar branches sem autorização específica.

---



## Consolidação controlada e correções preventivas — 04/12/2026

**Estado vigente:** três branches `integration/admob-final` criadas a partir dos HEADs cumulativos homologados. Nenhum merge, fechamento de PR anterior, alteração de main ou publicação. As 13 PRs empilhadas são preservadas como histórico/rollback até integração autorizada. Novas PRs consolidadas, todas draft e mergeable nas bases consultadas:

| Projeto | PR consolidada | SHA funcional auditado |
|---|---|---|
| Base Kotlin | [#19](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/pull/19) | df9cc337199007a076e162ebc752861d485ec611 |
| QR Studio | [#20](https://github.com/sistemacodigolucrativo/QR-Studio/pull/20) | cf7cbeb167afd6531af2ce3a0286da5a6b937fcc |
| Universal Build | [#18](https://github.com/sistemacodigolucrativo/Universal-Build/pull/18) | 7b759a57d2da15f5f60e8d2c2a3eb4d088be2a1d |

Auditoria anterior: 13/13 PRs sem conflito textual e 23/23 execuções PR aprovadas; 8/8 nos HEADs documentais anteriores. Não confundir aprovação anterior com aprovação do novo código. Diferenças confirmadas antes deste commit documental: 17 arquivos funcionais/testes/workflow por projeto Android, 1 workflow no Universal Build; 52/52 blobs core idênticos. CoinLedger, CoinWallet, RewardedWalletPanel, IDs/JSON, HomeViewModel e HomeScreen não modificados. Base off, QR live, +1/+5 preservados.

| Apontamento | Correção implementada, aguardando regressão |
|---|---|
| AUD-001 | AdConsentGate bloqueia solicitações até resolução UMP; geração invalida caches e respostas antigas; Banner/Native recriam views/leases após mudança de privacidade, fullscreens verificam permissão. |
| AUD-002 | Refresh de consentimento independente da inicialização SDK; reavalia após opções, tenta inicializar e pré-carregar se permitido; reentrada em onResume para refresh não resolvido. Nesta revisão aguarda resultado UMP antes de novas solicitações, reaproveita consentimento válido em falha de atualização. |
| AUD-003 | Guard central de apresentação fullscreen/privacidade, deduplicação do fim de interstitial e 30s de separação também antes do Rewarded voluntário após outros fullscreen; repetição voluntária Rewarded→Rewarded preservada. |
| AUD-004 | Tentativas natural e App Open persistidas em preferências separadas (universal_ad_frequency), relógio monotônico e rebasing conservador após reboot. Contador de três transições continua local, reinício não concede tentativa adicional. apply é gravação assíncrona; não garante sobrevivência a encerramento abrupto imediato. |
| AUD-005 | Native renova após expiração de 55min quando host em primeiro plano e não suprimido; sem loop de retry após no-fill. Não mede visibilidade exata do slot no scroll. |
| AUD-006 | Build type debug sobrescreve modo/IDs, incluindo prodDebug; CI verifica BuildConfig e recursos gerados. dev/staging continuam demonstrativos quando ativos; prodRelease live preservado. |
| AUD-007 | safeDrawingPadding na Activity para barras e recortes/IME, sem alterar telas ou regras de QR. Validação visual em aparelho pendente. |

Novos testes de AdConsentGate, FullScreenSeparation, AdFrequencyStore e verificação gerada de prodDebug. Alterações implementadas, não homologadas ainda. Referências UMP e Native: https://developers.google.com/admob/android/next-gen/privacy e https://developers.google.com/admob/android/next-gen/native .

**Publicação separada:** Universal Build agora propõe Pages apenas via workflow_dispatch na main, com verificação do contrato AdMob; sem push automático. Workflow permanece em PR, comportamento da main atual ainda automático até consolidação autorizada. Nenhum deploy foi disparado.

**CI do código funcional:** Universal [47347836983](https://github.com/sistemacodigolucrativo/Universal-Build/actions/runs/47347836983) success; Base [47347820044](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/actions/runs/47347820044) e [47347820761](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/actions/runs/47347820761), QR [47347828225](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47347828225) e [47347828153](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47347828153) em execução na consulta inicial. Consultar resultados atuais; novos commits docs podem acionar novos gates.

**APK de regressão:** [47347891127](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47347891127), fonte a656692e55c47de3cc82d032228f26b2b2c4ea58, test/admob-final-prod-release, release-apk/prod, assinatura com secrets existentes. Em execução na consulta inicial. Não instalar debug como homologação; usar dispositivo de teste AdMob. Workflow temporário excluído da integração. APK anterior 47320241445 permanece evidência de homologação da versão anterior.

**Critérios antes de merge:** CI verde nas três PRs; instalação compatível preservando saldo/histórico; consentimento inicial e mudança de opções; seis formatos, +1/+5, recusa e encerramento sem recompensa, retorno quente, frequência após reinício, Native e banner, ausência de inventário, tema/IME/barras, geração/compartilhamento/histórico QR; conferir configuração remota AdMob e conformidade Play, AAB assinado e autorização. Manter as três main, PRs antigas QR #8/#13 e demais branches até decisão. Integrar por merge commit (preserva ancestry), não squash sem revisão; não encerrar PRs nem apagar branches antes de verificar resultado. Nenhuma publicação Play. Os snapshots abaixo são históricos.

---



## Estado vigente — 04/12/2026 | homologação funcional dos seis formatos

**Resultado:** 6/6 formatos planejados implementados e demonstrados no QR Studio em APKs PROD assinados. O responsável confirmou expressamente que o Intersticial Premiado aumentou o saldo em exatamente 5 Coins e que o saldo persistiu. A captura anterior mostra a introdução de 5 Coins com Pular/Assistir. A evidência é relato de uso e captura da introdução, não log independente de impressão/recompensa. Os demais formatos têm evidências anteriores. CI aprovado não equivale a certificação AdMob/Play ou aprovação de todos os casos de ciclo de vida. A etapa seguinte é auditoria de regressão/conformidade e consolidação mediante autorização, não implementar um sétimo formato.

### Repositórios e rastreabilidade

Branch funcional vigente nos três repos: `implementation/admob-rewarded-interstitial`. Os HEADs abaixo foram conferidos antes deste commit documental.

| Repositório | HEAD auditado | main preservada | Papel |
|---|---|---|---|
| [Base Kotlin](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate) | fc53666a449a8fb673c23293cdc99f820008f206 | d383af3e8dfa77b9d49e6113cf578e3e9b18d5bc | Template genérico e módulo ads |
| [QR Studio](https://github.com/sistemacodigolucrativo/QR-Studio) | 19a2d02fcd23b5d5dfa0ca1b8f1b61dd3642811e | af853418f838605f511133338326817cf78c5543 | App derivado e homologação física |
| [Universal Build](https://github.com/sistemacodigolucrativo/Universal-Build) | bec5ec151f42edef5a552ca7f93b798dc5a74f4e | ca7a7be9aa682bf398053017ef4eace31c782f1c | Console, schema, build e assinatura |

**46/46 blobs de core/** idênticos por SHA entre Base e QR. Configuração auditada: Base off, App ID e todas as unidades vazias, seis flags false. QR live, seis flags true, App ID final 2486391982. Schema v1, extensões opcionais appOpen/native/rewardedInterstitial preservam projetos legados. Console não altera o APK instalado nem o prêmio remoto do AdMob. As três extensões do console ainda não estão na main publicada. Não copiar IDs comerciais ao criar outros apps.

| Formato / chave | Final do ID QR | Prêmio | Regra vigente / evidência |
|---|---|---:|---|
| Banner / banner | 7411415601 | 0 | Rodapé adaptativo; captura claro/escuro; consolidado na main |
| Interstitial / interstitial | 3342995856 | 0 | Novo QR Code, três transições elegíveis, cooldown 120s compartilhado; captura/retorno confirmado |
| Rewarded / rewarded | 5053156639 | 1 | Opt-in pelo botão, crédito somente após callback; saldo acumulado e persistência confirmados |
| App Open / appOpen | 8241767614 | 0 | Retorno quente após 60s, cache disponível, intervalo 300s e separação 30s; aprovado pelo responsável |
| Native Advanced / native | 5928475791 | 0 | Slot após histórico, Publicidade, AdChoices, vídeo e CTA; captura demonstra exibição |
| Rewarded Interstitial / rewardedInterstitial | 1533723188 | 5 | Alternância com comum quando ambos disponíveis; introdução Pular/Assistir, sem avanço automático, oferta consome oportunidade; captura da introdução e relato +5/persistência |

Parâmetros de frequência são escolhas internas, não exigências universais do Google. O App Open não é disparado a frio; cache de 55min nos formatos que o utilizam, supressão do banner/Native na abertura, guardas de exclusão de tela cheia. A Base oferece infraestrutura, não força gatilhos específicos de QR no contador demonstrativo. Nenhum resgate/limite de QR foi implementado.

### Carteira de Coins

CoinWallet/CoinLedger: saldo Long em SharedPreferences privadas universal_coins / balance, inicial zero, StateFlow atualizado após persistência. Rewarded comum +1; Intersticial Premiado +5 na mesma carteira. Crédito atômico positivo, proteção contra overflow e falha de gravação, RewardOnce contra repetição do evento por exibição. Sem crédito por simples clique, impressão, recusa ou fechamento sem evento de recompensa. O valor prometido é fixo por formato; divergência do SDK de 5/Coin no Intersticial Premiado é logada e o app honra +5 após evento válido. Quantidade numérica 5 e item Coin devem ser confirmados no AdMob, pois a captura anterior mostrava 1 5Coin; não houve edição nem verificação posterior do painel remoto. Rewarded comum deve usar 1/Coin. Saldo persistente em sessões foi confirmado, mas não há conta/sincronização remota, recuperação garantida após desinstalação ou antifraude de servidor. trySpend é API para futuro resgate; 10 Coins por 10 QR Codes adicionais é exemplo, não regra ativa. Coins internos, não transferíveis, sem conversão monetária.

### CI, APK e evidências

Oito execuções relativas aos HEADs auditados concluídas com success, consultadas diretamente no GitHub:

- Base: [gate push 47320347430](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/actions/runs/47320347430), [gate PR 47320354432](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/actions/runs/47320354432), [integração 47320354848](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/actions/runs/47320354848).
- QR: [gate push 47320366773](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47320366773), [gate PR 47320377966](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47320377966), [integração 47320378466](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47320378466).
- Universal: [47320387804](https://github.com/sistemacodigolucrativo/Universal-Build/actions/runs/47320387804), [47320397318](https://github.com/sistemacodigolucrativo/Universal-Build/actions/runs/47320397318).

Último APK PROD: [run 47320241445](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47320241445), completed/success, branch test/admob-rewarded-interstitial-five-coins-prod-release, SHA 9dc317af2997c079f84b95a4972480a5ac7ac99a. [Artifact 15833306373](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47320241445/artifacts/15833306373), Android-QR-Studio-2-release-apk, 3.470.772 bytes, não expirado na consulta, expiração prevista 18/12/2026 10:57:41 UTC. Não houve inspeção independente do APK/certificado ou vinculação criptográfica da captura ao binário instalado nesta atualização. Histórico de builds anteriores preservado abaixo. Gates incluem testes de crédito misto, duplicidade, overflow, persistência, rotação e frequência; compilar AndroidTest não é executar em aparelho. Novos commits documentais geram novos HEADs e podem acionar CI próprio.

Padrão obrigatório: homologação física com APK prodRelease assinado, release-apk / prod / project_dir=. / android_module=app / java_version=17, aparelho AdMob registrado como teste. Debug apenas CI/diagnóstico interno. AAB unsigned não publicável; AAB assinado e verificação Play são etapas distintas. Instalar sobre versão compatível sem limpar dados. Não clicar nos próprios anúncios ou produzir tráfego artificial. Não publicar secrets. Workflow temporário de homologação não deve entrar em main.

### PRs abertas e ordem de consolidação

| Etapa | Base Kotlin | QR Studio | Universal Build |
|---|---|---|---|
| Interstitial | [#14](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/pull/14) | [#15](https://github.com/sistemacodigolucrativo/QR-Studio/pull/15) | suporte anterior |
| Rewarded + Coins | [#15](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/pull/15) | [#16](https://github.com/sistemacodigolucrativo/QR-Studio/pull/16) | suporte anterior |
| App Open | [#16](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/pull/16) | [#17](https://github.com/sistemacodigolucrativo/QR-Studio/pull/17) | [#15](https://github.com/sistemacodigolucrativo/Universal-Build/pull/15) |
| Native | [#17](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/pull/17) | [#18](https://github.com/sistemacodigolucrativo/QR-Studio/pull/18) | [#16](https://github.com/sistemacodigolucrativo/Universal-Build/pull/16) |
| Rewarded Interstitial +5 | [#18](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/pull/18) | [#19](https://github.com/sistemacodigolucrativo/QR-Studio/pull/19) | [#17](https://github.com/sistemacodigolucrativo/Universal-Build/pull/17) |

13 PRs de implementação abertas em draft. QR #8 e #13 antigas também permanecem abertas; revisar sobreposição antes de fechar/mesclar. Banner já consolidado anteriormente. Após autorização: auditar bases/diffs, retirar draft somente após aprovação, integrar de baixo para cima respeitando dependências, retarget e conferir gates por etapa, comparar core na main, produzir APK PROD e AAB assinado pelo Universal Build, validar regressões. Deploy do painel Pages e distribuição Play são ações separadas, não autorizadas nesta atualização documental.

### Revisar depois — pendências ativas, não encerradas

- Recusar introdução do Intersticial Premiado e confirmar sem crédito, sem anúncio substituto e uso normal; fechar Rewarded e Intersticial Premiado antes do evento, confirmar sem crédito; validar +1/+5 na mesma instalação sem duplicidade e após atualização compatível. A persistência atual está confirmada, mas a divergência anterior 3→0 no Native não tem causa estabelecida.
- Validar alternância/cooldown compartilhado 120s/3 transições, separação 30s, App Open 60s/300s, ausência de inventário, falhas e guardas de todos os quatro fullscreen; retorno de anúncio, share, rotação, bloqueio, reinício e ciclo UMP. Avaliar persistir frequência além do processo; não confundir limites implementados com conformidade integral.
- Native Validator, consentimento e invalidação dos caches de todos os formatos; atribuição/AdChoices, vídeo, área de clique SDK, tema e acessibilidade. A sobreposição de cabeçalho na barra de status/teclado observada nas capturas segue aberta; nenhuma correção visual foi autorizada nesta etapa.
- Confirmar configuração remota do AdMob 5/Coin e 1/Coin, dispositivo de teste, tráfego inválido, prontidão, app-ads.txt, público-alvo/Families (não habilitar App Open em apps Families), política pública/in-app, Data safety, classificação, declaração de anúncios, LGPD e requisitos vigentes Play. SSV, idempotência servidor e antifraude antes de benefícios sensíveis/sincronização.
- Revisar avisos Node.js/setup-java sem atualizar automaticamente, testes em outras ROMs/telas/tema e executar testes instrumentais. Revisar autorização de publicação, assinatura real do AAB, regressão do console autenticado e download; nenhum deploy/publicação comprovado nesta atualização.

---

## Histórico de implementação — snapshots anteriores (não vigentes)

Os registros a seguir preservam as fases de 1/4/5 formatos, recompensa inicialmente de 1 Coin no Intersticial Premiado e status de CI pendentes naquela data. Em caso de divergência, prevalece o estado vigente acima; não apagar evidências históricas.



## Ajuste de economia — 04/12/2026

Regra aprovada: Rewarded comum +1 Coin; Intersticial Premiado +5 Coins após o evento de recompensa. Os demais formatos não creditam Coins. A carteira existente, a chave de persistência, os saldos anteriores e a frequência não são modificados. Crédito positivo atômico, prevenção de overflow, persistência antes de publicar, deduplicação por anúncio. Introdução e confirmação do Intersticial Premiado exibem 5 Coins; caso os metadados de recompensa do SDK sejam diferentes de 5 / Coin, o app registra divergência e honra os 5 Coins prometidos após callback válido. O responsável precisa configurar o bloco AdMob final 1533723188 com quantidade 5 e item Coin; a captura anterior mostrava 1 5Coin e o estado remoto corrigido ainda não foi verificado. Universal Build não altera o painel AdMob; não houve mudança funcional no console. Nenhum resgate ou limite de QR implementado.

Fonte funcional: Base 7c58e423501a03f6fcf272d2e68ccb896d9aec4b, QR a6770f127e33949a26417bdcdfe6567e334dc811; 46/46 blobs de core idênticos. Três testes novos: acúmulo misto +1/+5 e reabertura simulada, crédito único de 5 apesar de callback repetido, overflow/valor inválido/falha de persistência. CI Android pendente no momento do registro. [APK PROD assinado corrigido — run 47320241445](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47320241445), fonte 9dc317af2997c079f84b95a4972480a5ac7ac99a, conclusão e artifact a confirmar. Testar em dispositivo cadastrado como teste: anotar saldo, recusar introdução sem crédito, aceitar e confirmar +5, Rewarded comum +1, reabrir sem perder saldo. A diferença 3→0 observada na versão Native continua sem causa confirmada, assim como a sobreposição da barra de status. Não mesclar ou publicar sem autorização. Todas as referências anteriores a +1 do Intersticial Premiado são históricas.


## Atualização incremental — Intersticial Premiado (Beta) — 04/12/2026

**Etapa atual:** seis formatos implementados em branches, cinco demonstrados no QR Studio. Intersticial premiado aguarda CI e homologação física. Não confundir código implementado, CI, aprovação física, merge e distribuição. Os snapshots anteriores abaixo são históricos.

| Projeto | Revisão funcional antes dos commits documentais | PR empilhada sobre Native |
|---|---|---|
| Base Kotlin | 7cdb22654aaf4aecf26e3f0381576f22c372e3ea | [#18](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/pull/18) |
| QR Studio | 865261472465021edb01b5c90663fdc97c9bb43c | [#19](https://github.com/sistemacodigolucrativo/QR-Studio/pull/19) |
| Universal Build | d58a2dbd8f74d06e6e85c922b37f7d59b38bcec7 | [#17](https://github.com/sistemacodigolucrativo/Universal-Build/pull/17) |

Verificados 46/46 blobs de core idênticos. JSON v1 opcional `rewardedInterstitial`; QR Studio seis IDs live ativos, unidade nova final 1533723188, Base off sem IDs próprios. ID de demonstração 5354046379. O novo formato compartilha três transições elegíveis e intervalo mínimo configurável (120s padrão) com Interstitial comum. Alterna com ele quando ambos disponíveis, primeiro premiado; sem substituição após recusa. Introdução Pular/Assistir sem temporizador, recompensa 1 Coin após callback, deduplicação, cache 55min, UMP, reserva contra sobreposição e cancelamento da introdução ao sair. Separação 30s após outros fullscreen para transições naturais. Sem alteração da carteira persistente, chave, saldo inicial, débito ou limites do produto. A Base disponibiliza API genérica; QR usa Novo QR Code. 

**Nativo demonstrado:** captura de 04/12/2026 07:17 mostra Publicidade, AdChoices, vídeo, CTA e banner. Build Native PROD [47312715156](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47312715156), sucesso, artifact 15829593465 disponível na consulta. Saldo visível 0 Coins vs 3 anteriormente; motivo não confirmado (não presumir desinstalação nem regressão). Cabeçalho sobre barra de status também observado. Investigar ambos separadamente; não alterados nesta etapa.

**CI e APK:** Universal Build [47315644579](https://github.com/sistemacodigolucrativo/Universal-Build/actions/runs/47315644579) aprovado. Android gates Base 47315553871, QR 47315461682 iniciados; consultar status atualizado. [Build físico PROD assinado 47315728714](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47315728714), fonte 72d1049e2e77f80526947dc08223b598a029364d, release-apk/prod; conclusão/artefato ainda não confirmados ao criar este registro. Testar exclusivamente com dispositivo de teste AdMob. Recusa sem crédito/anúncio substituto, aceitação e +1 pelo callback, fechamento antes de earn sem crédito, persistência/reinstalação compatível, rotação e retorno, alternância e cooldown, conflito de formatos, no-fill. Consolidar somente com autorização e gates finais, de baixo para cima, sem merge de YAML temporário. Nenhuma publicação Play ou Pages autorizada. Revisar depois continua válido.


## Atualização incremental — Native avançado (04/12/2026)

O snapshot App Open abaixo permanece como registro histórico. A etapa atual é `implementation/admob-native`, empilhada sobre App Open nos três projetos. Progresso: quatro formatos demonstrados no QR Studio, quinto implementado e em homologação, Rewarded Interstitial não iniciado. Não considerar Native aprovado antes de CI e teste físico.

| Projeto | Fonte Native (antes de atualização documental) | PR |
|---|---|---|
| Base Kotlin | 606c8d4f094294045af7af6ad2f747f51fdd9b99 | [#17](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/pull/17) |
| QR Studio | 0b7a9950707d35e8d11c3ed3e51ebaf9a524941d | [#18](https://github.com/sistemacodigolucrativo/QR-Studio/pull/18) |
| Universal Build | 9bdd502fc15c40968cbf0e901e93729c1de3ae4b | [#16](https://github.com/sistemacodigolucrativo/Universal-Build/pull/16) |

Native Advanced: extensão opcional `units.native` / `enabled.native` no schema v1; retrocompatibilidade com branches sem Native/App Open. QR Studio em live, cinco IDs ativos, Native final 5928475791; Base permanece off e sem IDs comerciais. Teste oficial 2247696110. NativeAdPanel injeta slot pelo app, preserva feature sem dependência SDK, posição após histórico no QR. NativeAdView/MediaView, identificação Publicidade, AdChoices, assets reais e cores semânticas. Sem cliques programados, Coins, cobrança ou placeholder em no-fill. Carregamento único por montagem elegível, após UMP e SDK, com NativeAdLease para descarte inclusive callbacks tardias/expiração 55min; supressão visual durante App Open e exclusão de retorno após clique inline. Revisar Native Validator em aparelho de teste, tema, media, CTA, contraste, scroll, consentimento, falhas e regressões. Não alegar conformidade certificada.

Primeiro gate QR [47312191989](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47312191989) detectou formatação Kotlin e nome de declaração, corrigidos nos dois projetos sem alterar gates. [Universal Build 47312496092](https://github.com/sistemacodigolucrativo/Universal-Build/actions/runs/47312496092) aprovado na fonte acima. Novas verificações Android/PR devem ser consultadas. Build físico exclusivo: [47312715156 — APK PROD assinado](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47312715156), fonte b6b779da26e591d59bfce7ef5fa41697e58238f8, parâmetros release-apk/prod, execução ainda não confirmada como concluída quando iniciado este registro. Consultar conclusão e artifact antes de instalar. Usar dispositivo cadastrado como teste AdMob. Não mesclar branches nem publicar sem autorização.


**Retrato técnico: 04/12/2026.** Conferência de branches, commits, PRs, árvores Git, configuração e workflows via GitHub. Este documento distingue código em branch, aprovação de CI, evidência no aparelho do responsável e merge. Não equivale a certificação AdMob/Play nem publicação. Os SHA abaixo referem-se à fonte funcional auditada antes desta atualização exclusivamente documental; commits documentais posteriores podem mudar o HEAD sem mudar a fonte.

## 1. Inventário e responsabilidades

| Projeto | Papel | Fonte funcional auditada | main verificada |
|---|---|---|---|
| [Base Kotlin](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate) | Template Android reutilizável, SDK, UMP, carteira, design system, testes | [1e696b0](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/commit/1e696b06c46ccf63282afce4539d6b2a86662ab7) | d383af3e8dfa77b9d49e6113cf578e3e9b18d5bc |
| [QR Studio](https://github.com/sistemacodigolucrativo/QR-Studio) | App derivado real, geração local de QR, histórico Room, compartilhamento de texto, homologação dos anúncios e Coins | [6db6ccb](https://github.com/sistemacodigolucrativo/QR-Studio/commit/6db6ccb81c627285f5db59ea35eacd01a2e70b67) | af853418f838605f511133338326817cf78c5543 |
| [Universal Build](https://github.com/sistemacodigolucrativo/Universal-Build) | Console estático, contrato JSON por branch, automação GitHub Actions, assinatura e artefatos; sem backend publicitário ou de carteira | [bc22341](https://github.com/sistemacodigolucrativo/Universal-Build/commit/bc223414ec28a2c9c8da7f7c1f18412edd688e63) | ca7a7be9aa682bf398053017ef4eace31c782f1c |

Branch funcional mais recente nos três projetos: `implementation/admob-app-open`. Base Kotlin e QR Studio compartilham **36/36 arquivos de core/** com os mesmos SHA de blob (18/18 em core/ads/); módulos de produto, identidade, navegação, recursos e configurações por app podem divergir intencionalmente. Base permanece `off`, sem IDs próprios. QR Studio nessa branch tem `live`, quatro formatos ativos, App ID final 2486391982, banner 7411415601, interstitial 3342995856, rewarded 5053156639 e App Open 8241767614. IDs completos no JSON do QR Studio, não em outros apps. Main do QR Studio tem apenas banner ativo; a main da Base tem todos os formatos desligados e ainda não declara appOpen.

Identidades: Base `br.com.universalbuild.kotlinmaster`, QR `br.com.sistemacodigolucrativo.qrstudio`. Ambos versionName 0.1.0/versionCode 1 nos app-config.properties auditados, SDK min 24, compile/target 36, JDK 17. O SDK de anúncios compartilhado é GMA Next-Gen 1.7.0 e UMP 4.0.0. Não interpretar nome/numeração de artefato como versionCode confirmado de um APK.

## 2. Progresso de monetização — 4/6 (66,7% demonstrados)

| Formato | Implementação e regra atual | Evidência no QR Studio | Consolidação |
|---|---|---|---|
| Banner | AdMobFooter adaptativo, rodapé, padding de navegação, contraste, recuperação UMP; 16dp extra perto da carteira; supressão durante App Open | Banner observado em release, temas claro/escuro | Base #13 e QR #14 mescladas; ajustes posteriores em branches |
| Interstitial | AdMobRuntime + InterstitialFrequency: três transições elegíveis e 120s padrão entre tentativas; cache 55min; gatilho QR Novo QR Code após resultado | Tela cheia em captura, fechamento/retorno confirmado; intervalo físico ainda pendente | PRs abertas |
| Rewarded | Opt-in explícito, SDK onUserEarnedReward, uma recompensa por evento de anúncio; guarda contra chamadas duplicadas e conflito de tela cheia; cache 55min | Exibição, recompensa, persistência relatada; saldo 3 Coins visível após correção do contraste. Não inferir crédito por todo fechamento; validar fechamento antecipado e incrementos isolados | PRs abertas |
| App Open | Somente retorno quente à Activity principal; 60s em segundo plano; 300s entre tentativas; separação 30s de outros anúncios de tela cheia; cache 55min; sem espera/injeção tardia na abertura a frio | Responsável disse "Aprovado" após instrução de retorno com app em segundo plano; sem log/screenshot dessa exibição no registro | PRs abertas |
| Native | Nativo avançado, requer identificação publicitária, ponto de exibição, SDK, configuração, testes e ID | Não iniciado | Planejado, próximo |
| Rewarded Interstitial | Formato distinto de Rewarded; requer introdução/recusa e requisitos próprios | Não iniciado | Planejado |

A aprovação funcional de quatro formatos não encerra a matriz de conformidade. Não há prova de receita, preenchimento contínuo de inventário, validação de todas as ROMs ou aprovação pelo Google.

## 3. Coins: mapa do contrato

- `CoinWallet` usa SharedPreferences privadas `universal_coins`, chave `balance` (Long), inicial 0, uma carteira local por instalação/app. `CoinLedger` publica StateFlow após persistência bem-sucedida; não credita em falha, não deixa saldo negativo ou overflow. `RewardOnce` impede duplicidade da callback de uma exibição, não é antifraude distribuído.
- `RewardedWalletPanel` exibe saldo acumulado, botão "Assistir anúncio (+1 Coin)" e mensagem de sucesso/indisponibilidade/falha de gravação. O texto +1 é o prêmio por anúncio, não o saldo. Saldo em titleLarge/onBackground; botão e mensagem também usam onBackground.
- **Somente Rewarded com evento de recompensa concede exatamente 1 Coin**, independentemente da quantidade de impressões, clique ou fechamento. Banner, Interstitial e App Open não concedem Coins.
- `trySpend(cost)` é API de débito disponível, sem interface ou regra de resgate habilitada. Não limitar a geração de QR Codes agora. Exemplo futuro a decidir: 10 Coins por 10 gerações adicionais, franquia e política de resgate ainda indefinidas.
- Saldo não transferível, não conversível em dinheiro e sem sincronização/conta remota; instalação sobre versão assinada compatível deve preservar dados; limpar dados/desinstalar pode apagar saldo. SSV/ledger idempotente de servidor, antifraude e recuperação ficam pendentes para benefícios sensíveis ou sincronizados.

## 4. Rastreabilidade das implementações e PRs

| Etapa | Base Kotlin | QR Studio | Universal Build |
|---|---|---|---|
| Banner consolidado | [#13](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/pull/13) merged | [#14](https://github.com/sistemacodigolucrativo/QR-Studio/pull/14) merged | Contrato v1 anterior em main |
| Interstitial | [#14](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/pull/14) / 6dcb848a916e34e034e6c2707adbd1a980bb4e6f | [#15](https://github.com/sistemacodigolucrativo/QR-Studio/pull/15) / 2db52021c75d88393513414bc51d775a8afaed2f | Configuração já suportada |
| Rewarded + Coins + contraste | [#15](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/pull/15) / e16f21cc25fb1c706a8eb628af9abab520feede1 | [#16](https://github.com/sistemacodigolucrativo/QR-Studio/pull/16) / 67e8f73ab45ff1400f163d64ba25b01ae203b0ee | Configuração já suportada; carteira no Android |
| App Open | [#16](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/pull/16) | [#17](https://github.com/sistemacodigolucrativo/QR-Studio/pull/17) | [#15](https://github.com/sistemacodigolucrativo/Universal-Build/pull/15) |

As sete PRs de implementação posteriores ao banner estão abertas em rascunho. Dependências empilhadas: Interstitial -> main; Rewarded -> Interstitial; App Open -> Rewarded. O painel App Open tem PR independente -> main. Não fazer merge duplicado nem de branches temporárias; após autorização e gates, integrar de baixo para cima, conferir bases/diffs, retarget conforme necessário e executar gates finais. PRs QR #8 e #13 antigas continuam abertas (experimento/banner UMP); revisar sobreposição com #14 já consolidada antes de fechar/mesclar. Não publicamos release ou Pages novos nesta auditoria.

## 5. CI e APKs efetivamente gerados

CI na revisão funcional App Open: **8/8 execuções concluídas com sucesso**, três Base, três QR e duas Universal Build. Os gates Android executam validação Python, Gradle validateAppConfig, ktlint/detekt, assembleDevDebug, assembleProdRelease, bundleProdRelease, testes de feature e core/ads, compilação do AndroidTest e lint. Não confundir compilação de AndroidTest com execução em aparelho. Testes da carteira cobrem persistência simulada, saldo, débito insuficiente, falha, duplicidade e overflow; AppOpenGate cobre abertura a frio, retorno curto, cooldown, exclusão e separação.

- Base: [push 47302424878](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/actions/runs/47302424878), [PR 47302475684](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/actions/runs/47302475684), [integração 47302476293](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/actions/runs/47302476293).
- QR: [push 47302432667](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47302432667), [PR 47302480742](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47302480742), [integração 47302481660](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47302481660).
- Universal: [push 47302318142](https://github.com/sistemacodigolucrativo/Universal-Build/actions/runs/47302318142), [PR 47302488184](https://github.com/sistemacodigolucrativo/Universal-Build/actions/runs/47302488184).

| Etapa | SHA da fonte do APK | Workflow PROD aprovado | ID artifact |
|---|---|---|---|
| Banner diagnóstico | 7348ec9c3ccf36c92b4ddcd18397773161281a4a | [47281005787](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47281005787) | 15815073209 |
| Interstitial | 8011f070816026c7b8e198afcd24f3639aa9fc57 | [47288814140](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47288814140) | 15819876521 |
| Rewarded | 3ee110980888550439826f826de43f06b215a093 | [47296723780](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47296723780) | 15821234635 |
| Contraste e separação | 8e721326d8e69708eda20ad20c3316afdeb3bdd1 | [47300179405](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47300179405) | 15822834048 |
| App Open | ae6cfb45cb33969eeba813787f679c8311d1054d | [47304499101](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47304499101) | [15826355794](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47304499101/artifacts/15826355794) |

Todos os cinco artifacts estavam disponíveis na consulta, com expiração prevista em 18/12/2026. O último ZIP tem 3.461.257 bytes; workflow release-apk job 144943957138 concluído, etapa Compilar e verificar artefatos aprovada. Não houve inspeção independente do certificado no arquivo binário nesta auditoria. QR Studio não tinha GitHub Releases na consulta; artifact não é GitHub Release nem envio ao Play.

## 6. Padrão operacional obrigatório — definido pelo responsável

Homologação física: entregar sempre **APK prodRelease assinado** (não devDebug) após implementação. Debug é exclusivo de CI e diagnóstico interno. Gate normal produz devDebug e prod AAB unsigned; não oferecer um deles como APK PROD. Via workflow `.github/workflows/universal-build.yml` na branch funcional, parâmetros `build_target=release-apk`, `android_flavor=prod`, `project_dir=.`, `android_module=app`, `java_version=17`. Assinatura depende dos quatro secrets próprios, nunca registrar valores. O motor reutilizável usa `@main`. Quando não houver dispatch disponível pela integração, workflow temporário em branch separada, restrito ao push do próprio arquivo, sem misturar com PR de produto; não deixar gatilho temporário na main. Verificar run, SHA, artifact, assinatura e flavor. Instalar atualização compatível sem apagar dados. Registrar aparelho como dispositivo de teste AdMob mesmo em PROD, não clicar nos próprios anúncios nem gerar tráfego artificial. AAB assinado e publicação Play são etapas distintas.

Contrato v1 continua compatível: App Open opcional, `units.appOpen` + `enabled.appOpen`. Projetos legados sem as chaves não recebem controles ativos no novo console. `off` não solicita ads; dev/staging usam IDs oficiais de teste quando habilitados; `prod` em test/off não solicita, live exige IDs válidos. Alterações no JSON exigem recompilar. PR do novo painel ainda não está em main nem foi validada no Pages publicado.

## 7. Revisar depois — pendências e próximos passos

- **P0 antes de distribuição pública:** reavaliar ciclo UMP a cada inicialização pertinente e consentimento antes de todas as solicitações; revisar invalidação de caches de todos os formatos após alterações de privacidade (App Open já invalida seu próprio cache no callback, os demais ainda precisam revisão); verificar conta AdMob, mensagens, políticas de tráfego inválido e dispositivo de teste.
- **P1:** confirmar em dispositivo teste de Interstitial 120s/3 transições e limites após reinício; persistir frequência se necessário; fechar Rewarded antes de earn sem crédito, validar incrementos isolados e repetição sem inventário; App Open sem anúncio a frio, retorno curto, cooldown, recuperação do banner após 30s, conflitos com outros anúncios, retomada por share/rotacao/lock e consentimento. Controle de App Open/Interstitial ainda local ao processo. Revisar renderização da supressão do banner/temporização em dispositivos; aprovação pontual não prova todas as condições.
- **P1:** validar espaçamento/contraste em claro, escuro, gesto, teclado, orientação, telas menores/maiores e acessibilidade. Tema escuro com 3 Coins observado; restante não homologado. Alertas de Node.js/setup-java em workflows devem ser revisados sem mudanças automáticas de versão.
- **P1:** política de privacidade, acesso público/in-app, Data safety, declaração de anúncios, público-alvo, classificação, app-ads.txt, prontidão da conta/app, LGPD e regras Play. Não certificar conformidade; App Open não habilitar em apps Families. Revisar versão de SDK e políticas vigentes antes da publicação.
- **P2:** arbítrio de tela cheia compartilhado para todos os formatos (já há guardas entre os três atuais, mas ainda não validação integral), proteção de crianças/misto, SSV e ledger antifraude antes de benefícios sensíveis, configurar Native e Rewarded Interstitial separadamente.
- **Roadmap:** Native avançado, depois Rewarded Interstitial; validar IDs e políticas específicas, implementar em branch isolada e homologar diretamente PROD assinado com dispositivo de teste. Concluir testes pendentes, solicitar autorização explícita de consolidação, integrar PRs na ordem das dependências e atualizar este registro com SHAs finais. Não impor novos limites ao QR Code nem publicar sem autorização.

Detalhes técnicos completos e backlog histórico em [ADMOB-NATIVO.md](https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate/blob/implementation/admob-app-open/docs/ADMOB-NATIVO.md), [QR Studio](https://github.com/sistemacodigolucrativo/QR-Studio/blob/implementation/admob-app-open/docs/ADMOB-NATIVO.md) e [handoff Universal Build](https://github.com/sistemacodigolucrativo/Universal-Build/blob/implementation/admob-app-open/docs/AI-HANDOFF/README.md). Políticas de referência: https://support.google.com/admob/answer/6201362 , https://support.google.com/admob/answer/7313578 , https://support.google.com/admob/answer/9341964 , https://developers.google.com/admob/android/next-gen/privacy , https://developers.google.com/admob/android/next-gen/test-ads . Revalidar no momento da publicação.
