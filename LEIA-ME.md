# Ganso Irritante (Fabric, Minecraft 1.21.11)

> Este é o código-fonte. Ele ainda NÃO foi compilado nem testado no jogo.

## Como gerar o .jar (pelo navegador, sem instalar nada)
1. Crie uma conta e um repositório novo em github.com.
2. Extraia o zip e envie TODO o conteúdo (Add file > Upload files, arrastando os arquivos e pastas).
3. Confira se existe `.github/workflows/build.yml` no repositório. Se a pasta `.github` não subiu,
   use Add file > Create new file, digite esse caminho como nome e cole o conteúdo do arquivo.
4. Abra a aba Actions > "Compilar o ganso" > Run workflow.
5. Quando ficar verde, baixe "mod-do-ganso" no fim da página. Dentro está o .jar
   (use o que NÃO termina em -sources).
6. Se ficar vermelho, copie o erro do passo "gradle build" e peça a correção.

No PC, com Java 21 e Gradle 9.2.1: `gradle build` (o .jar sai em build/libs).

## Instalar
Fabric Loader 0.18.1+ e Fabric API. Em servidor, o mod precisa estar no servidor e em cada jogador.
No Modrinth: loader Fabric, versão 1.21.11, dependência obrigatória Fabric API.

## Comandos
| Comando | Efeito |
|---|---|
| /ganso invocar [nome] | chama um ganso (máximo 10 no mundo) |
| /ganso nome <nome> | renomeia os seus gansos |
| /ganso remover | manda embora os gansos que você invocou |
| /ganso paz | 1 minuto de trégua para quem está sendo azucrinado (recarga de 5 min) |
| /ganso enviar <jogador> | manda um dos seus gansos azucrinar outro jogador |
| /ganso recusar | liga/desliga: nenhum ganso te azucrina (e ninguém pode te enviar um) |
| /ganso evento [pega, patopato, estatua, esconde, ovo, mandou, pedagio, penas, quiz, digite, corrida, siga] | força um minievento |

Qualquer jogador pode usar os comandos, sem precisar de cheats.

## Travessuras
Falas por situação, roubo de item e armadura, rouba e come comida, troca itens da barra, muda o item
selecionado, pula na cara (com cegueira curta), empurra, pega item do chão, traz monstro montado
(se não houver por perto, cria um zumbi, exceto no pacífico), pega a arma na luta, chiado falso de
creeper, fecha baú, acorda você, arranca de barco/cavalo, deixa "presente" e anuncia conquista falsa.

## Minieventos (a cada 4 a 8 minutos)
- Pegue o Ganso: 3 toques em 45s
- Pato Pato Ganso: toque só no "GANSO!" (cuidado com "GANCHO")
- Estátua: não se mexa no "PARE!"
- Esconde-esconde: quente e frio por 60s
- Ovo Quente: devolva o ovo antes do tempo
- O Ganso Mandou: obedeça só quando o ganso mandar
- Pedágio: entregue o item pedido
- Chuva de Penas: junte 8 em 30s
- Quiz do Ganso: responda 1, 2 ou 3 no chat
- Trava-bico: digite a frase no chat
- Corrida: passe por 3 círculos de brilho
- Siga o Mestre: fique perto por 30s

Ganhou: prêmio e 2 minutos de paz. Perdeu: ganso na cara.

## Limitação conhecida
Se você se teletransportar para muito longe, o ganso pode ficar no chunk descarregado.
Ele volta a agir quando você retornar.

## Multiplayer
- O ganso só fala no chat para o alvo e para quem está a até 48 blocos (config `chatParaTodos` muda isso).
- Se o alvo sai do servidor, o ganso dorme em vez de azucrinar outra pessoa.
- Limites: 2 gansos por jogador e 20 no mundo.
- Coordenadas "denunciadas" pelo ganso são arredondadas para centenas de blocos.
- Config do servidor em `config/ganso.json` (criado na primeira vez): intensidade das travessuras (0.2 a 5),
  limites, desligar roubo de armadura, sequestro pela cabeça ou minieventos.

## Detalhes da 1.3
- O ovo do Ovo Quente não pode ser arremessado; se for largado com Q, volta para o inventário.
- Barco: o ganso sorteia entre ir montado, nadando ou voando ao lado, e nunca repete o último modo.
- Sequestro: ele pega você pela cabeça e voa por 11 a 18s, em linha reta e longe do chunk. Você só se solta
  depois de 6s (Shift) e ganha queda lenta ao ser solto. Nunca solta sobre lava ou vazio. Só na superfície do Overworld.
- Pulo na cara: cega e deixa lento por até 6s. Bata 3 vezes no ganso para tirá-lo.

## Troca de vítima (1.4)
Com vários jogadores online, o ganso troca de vítima sozinho a cada ~3 minutos (e logo depois de um minievento),
avisando no chat e indo até o novo alvo. Quem recusou gansos (`/ganso recusar`) nunca é escolhido.
Se a vítima sai do servidor, ele procura outra, desde que quem o invocou continue online; senão ele dorme.
Config: `variarAlvo` (true/false) e `trocarAlvoMinutos`. `/ganso enviar <jogador>` escolhe a próxima vítima na mão.
