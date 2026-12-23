# Aldeão Patinador (Minecraft 26.4, Fabric)

**Estado:** o código ainda NÃO foi compilado nem testado no jogo. Se a compilação falhar,
envie o trecho do log com "error:" para correção.

## Gerar o .jar pelo GitHub (sem instalar nada)
1. Crie um repositório em github.com e envie o CONTEÚDO desta pasta (inclusive `.github`).
2. Abra a aba **Actions**, escolha **build** e espere o sinal verde.
3. Baixe **mod-jar** e extraia o `.jar`.

A pasta `.github` é oculta: se ela não subir, use "Add file > Create new file",
digite `.github/workflows/build.yml` e cole o conteúdo.

## Ou no computador
Instale o JDK 25 e o Gradle (versão indicada em build.yml) e rode `gradle build`.
O arquivo sai em `build/libs/`.

## Instalar
Fabric Loader 0.20.1+ para 26.4; coloque o mod e o Fabric API em `.minecraft/mods`.

## Como funciona
- Nascimento: marca no `finalizeSpawn` e confere o chão no primeiro tick apoiado.
  Aldeões antigos nunca passam por isso. Curados de zumbi não contam.
- Dados salvos com o Data Attachment API do Fabric.
- Busca de gelo a cada 5 a 9 s, no máximo 4 caminhos; a IA vanilla continua ativa.
- Patinação: direção com curva limitada e aceleração gradual.
- Animação: rotação/inclinação do corpo e braços extras com a textura do aldeão.
  Aldeões bebês podem ter só o giro e a inclinação, pois usam outro modelo.

## Testes (num mundo de teste)
1. Faça uma pista de gelo 15x15 e use o ovo de aldeão sobre gelo, bloco de neve e
   grama nevada: os três devem patinar em até 1 minuto.
2. Use o ovo sobre pedra, ao lado da pista: não deve patinar.
3. Observe os truques por alguns minutos.
4. Negocie, espere anoitecer e aproxime um zumbi: ele deve parar de patinar.
5. Saia e entre no mundo: o patinador continua patinador.

Ajustes: `config/aldeaopatinador.properties`.
