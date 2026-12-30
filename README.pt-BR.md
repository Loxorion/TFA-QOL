# TFA QOL

[English](README.md) · [Português](README.pt-BR.md) · [Español](README.es.md)

## Mapas da raid

O raio da P1 e o pacote de tank de Ezekiel começam ligados em perfis novos. Suas escolhas salvas têm prioridade. As marcas manuais funcionam separadamente.

| Opção | O que aparece |
| --- | --- |
| Raio de Ocellus P1 | Referência contínua de alcance no estilo Radius Markers, centrada no NPC da P1. O padrão cobre três pisos a partir do centro e exclui o miolo 3×3. Ajuste o raio de 2 a 8 pisos, a cor, as opacidades de preenchimento e borda e a espessura de 1 a 4 px. Para ver só o contorno, use preenchimento de 0%. É uma estimativa visual que continua visível entre ataques. |
| Espelho de Ocellus P2 | Os 60 pisos numerados do espelho, todos juntos, com as cores e os números originais. |
| Ocultar espelho após P2 | Ligado por padrão. Com o pacote de espelho ativo, os pisos aparecem só enquanto o chefe da P2 está presente. Desative para manter os pisos durante toda a sala. |
| Tank de Ezekiel | Os 29 pisos de tank, DPS, retorno e movimento na sala de Ezekiel. |
| Pisos do tank de Ocellus | Na P3, as marcas ficam alinhadas com a face interna do boss. O contorno e o texto somem quando a plataforma cai. |
| Cantos do Void | Ativado por padrão. Marca até três cantos com piso visível e livre por plataforma na P3, evitando poças e buracos. |
| Incensários | Destaca os incensários disponíveis com o nome do deus. Saradomin em azul, Bandos em verde, Armadyl em dourado e Zaros em roxo. Ao usar, o contorno e o nome somem. Ajuste o tamanho em Incensários (%). |

Ajuste o preenchimento e a borda dos pisos separadamente. Desligue os textos para ocultar os nomes e números ou ajuste a fonte de 9 a 22 px. Os dois pacotes do Tile Packs estão incluídos localmente. Se os textos ficarem duplicados, desligue os pacotes repetidos no Tile Packs. O TFA conserva as configurações dos outros plugins.

[Fonte do Tile Packs, mapas 90 e 94](https://github.com/TrevorMDev/tile-packs/blob/88e8839038fa007a6163975c6ee7e40caaa33971/src/main/resources/com/tilepacks/tilePacks.jsonc) · [Licença BSD de duas cláusulas](src/main/resources/tfaassist/tile-packs-license.txt) · [Referência do Radius Markers](https://runelite.net/plugin-hub/show/radius-markers)

### Conferir a mudança

Com o plugin ativo, escolha **Language / Idioma → Português**. A primeira linha passa a mostrar **Idioma**. Passe o mouse sobre a opção seguinte para ler a dica. A preferência fica salva no perfil.

### Primeira raid

1. No RuneLite, procure **TFA QOL** na lista de plugins. Abra a engrenagem e selecione **Language / Idioma → Português**. Nomes de jogadores, itens e bosses seguem os nomes do jogo. Clique no crédito do painel lateral para abrir o repositório. Nas configurações, passe o mouse sobre o crédito para ver a URL.
2. Antes de entrar, junte a equipe na mesma **RuneLite Party**, no mesmo mundo. Entre na mesma raid e ative **Dano do grupo**. Para compartilhar dano, cada integrante precisa do TFA QOL com a opção ligada ou do **DPS Counter**. Para enviar resultados de especiais, ative também **Special Attack Counter**.
3. Abra o ícone do plugin na lateral. Fora da raid aparece um aviso para entrar. No lobby, **Nomes nas portas** identifica as portas. Durante o combate, confira o painel do chefe e a lista de dano.

### Escolher a posição dos indicadores

| Modelo de exibição | Como usar |
| --- | --- |
| Personalizado | Escolha **Posição dos chefes** e **Posição dos ajudantes** separadamente. Exemplo: chefe na tela, ajudantes acima da cabeça. |
| Sobre o chefe | Exibe as informações sobre os NPCs. Aumente **Altura sobre o monstro** se cobrirem a barra de vida. |
| Tudo na tela | Use Alt e arraste os painéis móveis. Ajuste **Texto do dano** para ler os totais. |
| Painel lateral | Abra o painel lateral para consultar os chefes e o dano da equipe. A lista de chefes omite os ajudantes. |

Em **Indicadores de monstros**, ative **Status dos monstros**. **Vida do monstro** controla a vida, **Defesa do monstro** mostra a defesa e **Especiais certeiros** e **Especiais errados** separam acertos e erros. Depois abra a seção do encontro e ajuste **Vida do chefe**, **Defesa do chefe** e **Especiais no chefe**. Os controles **Ajudantes** aplicam o mesmo filtro aos ajudantes. Para reduzir o espaço ocupado, diminua **Monstros pequenos (%)**. Em **Escala dos painéis (%)**, 100 mantém o tamanho original. Ajuste cada painel individualmente.

### Interpretar os resultados

- **Dano do grupo** soma o dano acumulado dos jogadores presentes na Party e na lista da raid. Dois golpes de 35 e 42 acrescentam 77. O nome do plugin DPS Counter identifica uma fonte de dados. A coluna mostra o total. `--` indica dados ausentes. Quem entrou tarde pode ver um total parcial.
- **HP** é uma porcentagem observada. Uma defesa de `~150 (60%)` significa uma estimativa de 150 pontos, cerca de 60% da defesa inicial. Passe o mouse no painel lateral sobre um chefe com dados de defesa para ver a estimativa de Ralos e o limite mínimo.
- Um especial carregado de Ralos tem dois impactos possíveis. Um acerto e um erro acrescentam um acerto ao contador e um aviso temporário de erro. Só o acerto reduz a estimativa. Dois colegas acertando os dois impactos somam quatro. Confira o alvo e o mundo antes de comparar resultados.
- Se os números faltarem, confira o grupo e a lista da raid nos dois clientes. Um jogador sem dados compartilhados pode continuar sem total. Ao assistir, a precisão depende dos eventos disponíveis.

### Marcas manuais

1. Em **Marcas pessoais**, ligue **Marcar pisos à mão** e escolha **Pular espelho** em **Rótulo**. Selecione o piso pessoalmente. Use Shift + botão direito onde houver **Walk here** e escolha **Marcar piso TFA**.
2. Para remover, repita o gesto e escolha **Remover marca TFA**. Para trocar o texto, remova a marca, altere **Rótulo** e marque novamente. **Cor do rótulo** escolhe a cor, **Opacidade interna (%)** controla o preenchimento, **Exibir texto da marca** oculta ou exibe o texto e **Tamanho do texto** ajusta o tamanho.
3. A troca de cena limpa as marcas temporárias. O painel abre direto na raid. Anotações antigas continuam no perfil do RuneLite.

### Exemplo para uma tela pequena

Escolha o painel lateral. Para acompanhar só a defesa e os acertos em um chefe, abra a seção da sala, desligue a vida do chefe e mantenha defesa e especiais ligados. Para voltar a acompanhar ajudantes, use o modo personalizado e confira as três caixas de ajudantes nessa sala. Em porcentagens de tamanho, 80 reduz em um quinto e 120 aumenta em um quinto. A opacidade controla a transparência da cor.

### Resolver problemas

| Sintoma | Verificação |
| --- | --- |
| A defesa parou de cair | Confira se o chefe chegou ao mínimo. Um acerto ainda pode ser registrado nesse ponto. |
| Vejo dano, mas faltam especiais | Verifique o Special Attack Counter no cliente que enviou o especial e ative os resultados na sala. |
| O painel aparece duas vezes | Confira a lista de plugins ativos e mantenha uma versão do TFA QOL. |
| Minha configuração está diferente da de outro cliente | Confira o perfil selecionado. O Hub usa `tfaqol` e o DEV usa `tfaassist`. Cada versão guarda suas próprias opções. |

### Dados e compilação

A Party transmite valores de dano e a indicação de alvo chefe. O plugin também lê os relatórios de especiais e DPS dos membros. Nomes vêm da Party. O painel usa a lista da raid para filtrar os participantes. Para compilar, use Gradle 8 com um JDK compatível com Java 11. Execute `gradle clean test jar` na raiz. O arquivo fica em `build/libs/`.

## Referência das opções

### Opções iniciais

| Opção | Padrão | Como funciona |
| --- | --- | --- |
| Idioma | English | Idioma do painel e das mensagens. |

### Geral

| Opção | Padrão | Como funciona |
| --- | --- | --- |
| Modelo de exibição | Personalizado | Escolha onde mostrar os indicadores. Em Personalizado, ajuste cada grupo. |
| Nomes nas portas | Sim | Mostra o nome do chefe na entrada de cada sala. |
| Dano do grupo | Sim | Soma o dano de quem está na Party e na raid. Ative DPS Counter ou TFA QOL em cada cliente. |
| Texto do dano | 13 | Muda o tamanho dos números de dano e dos nomes da equipe. |

### Marcas pessoais

| Opção | Padrão | Como funciona |
| --- | --- | --- |
| Marcar pisos à mão | Não | Use Shift e botão direito para marcar ou apagar. As marcas duram até a cena mudar. |
| Rótulo | Pular espelho | Escolha o rótulo da próxima marca. As anteriores conservam o texto. |
| Cor do rótulo | #71CEC0 | Ajusta a cor da borda e do texto das marcas manuais. |
| Opacidade interna (%) | 8 | Ajusta o preenchimento dos pisos marcados à mão. |
| Exibir texto da marca | Sim | Desative para manter apenas a borda e o preenchimento. |
| Tamanho do texto | 12 | Escolha o tamanho da fonte das marcas pessoais. |

### Aparência

| Opção | Padrão | Como funciona |
| --- | --- | --- |
| Opacidade do fundo (%) | 74 | 0% deixa esta parte invisível. 100% aplica a cor sólida. |

### Indicadores de monstros

| Opção | Padrão | Como funciona |
| --- | --- | --- |
| Posição dos ajudantes | Sobre a cabeça | Escolha onde exibir os dados dos ajudantes no modo personalizado. |
| Status dos monstros | Sim | Ativa os indicadores de vida e defesa dos monstros. |
| Posição dos chefes | Sobre a cabeça | Exibe a vida e a defesa acima do chefe ou em um painel móvel. |
| Vida do monstro | Sim | Mostra a vida restante em porcentagem. |
| Defesa do monstro | Sim | Mostra a defesa atual estimada e as reduções observadas. |
| Especiais certeiros | Sim | Conta acertos de membros da Party presentes na raid. Ative Special Attack Counter. Cada projétil de Ralos que acerta conta uma vez. |
| Especiais errados | Sim | Mostra por instantes os erros em vermelho. Erros preservam a defesa. |
| Tamanho dos ícones | 25 | Aumente o valor para dar mais espaço ao indicador. |
| Texto dos monstros | 14 | Aumente o valor para dar mais espaço ao indicador. |
| Monstros pequenos (%) | 70 | Ajuste o tamanho de Monstros pequenos. 100% mantém a escala original. |
| Altura sobre o monstro | 64 | Aumente o valor para dar mais espaço ao indicador. |

### Archive Guardian

| Opção | Padrão | Como funciona |
| --- | --- | --- |
| Vida do chefe | Sim | Mostra a porcentagem de vida do chefe desta sala. |
| Defesa do chefe | Sim | Mostra a defesa estimada do chefe desta sala. |
| Especiais no chefe | Sim | Mostra acertos e erros de especiais no chefe desta sala. |
| Vida dos ajudantes | Sim | Mostra a vida dos ajudantes desta sala. |
| Defesa dos ajudantes | Não | Mostra a defesa dos ajudantes desta sala. |
| Especiais nos ajudantes | Não | Mostra acertos e erros nos ajudantes desta sala. |

### Bork and the Smorks

| Opção | Padrão | Como funciona |
| --- | --- | --- |
| Vida do chefe | Sim | Mostra a porcentagem de vida do chefe desta sala. |
| Defesa do chefe | Sim | Mostra a defesa estimada do chefe desta sala. |
| Especiais no chefe | Sim | Mostra acertos e erros de especiais no chefe desta sala. |
| Vida dos ajudantes | Sim | Mostra a vida dos ajudantes desta sala. |
| Defesa dos ajudantes | Sim | Mostra a defesa dos ajudantes desta sala. |
| Especiais nos ajudantes | Sim | Mostra acertos e erros nos ajudantes desta sala. |
| Vida da torre | Sim | Mostra a vida das torres. |
| Defesa da torre | Sim | Mostra a defesa estimada das torres. |
| Especiais na torre | Sim | Separa acertos e erros de especiais nas torres. |

### Moia

| Opção | Padrão | Como funciona |
| --- | --- | --- |
| Vida do chefe | Sim | Mostra a porcentagem de vida do chefe desta sala. |
| Defesa do chefe | Sim | Mostra a defesa estimada do chefe desta sala. |
| Especiais no chefe | Sim | Mostra acertos e erros de especiais no chefe desta sala. |
| Vida dos ajudantes | Sim | Mostra a vida dos ajudantes desta sala. |
| Defesa dos ajudantes | Não | Mostra a defesa dos ajudantes desta sala. |
| Especiais nos ajudantes | Não | Mostra acertos e erros nos ajudantes desta sala. |

### Ocellus

| Opção | Padrão | Como funciona |
| --- | --- | --- |
| Vida do chefe | Sim | Mostra a porcentagem de vida do chefe desta sala. |
| Defesa do chefe | Sim | Mostra a defesa estimada do chefe desta sala. |
| Especiais no chefe | Sim | Mostra acertos e erros de especiais no chefe desta sala. |
| Vida dos ajudantes | Sim | Mostra a vida dos ajudantes desta sala. |
| Defesa dos ajudantes | Não | Mostra a defesa dos ajudantes desta sala. |
| Especiais nos ajudantes | Não | Mostra acertos e erros nos ajudantes desta sala. |

### Escala dos painéis (%)

| Opção | Padrão | Como funciona |
| --- | --- | --- |
| Painel dos ajudantes (%) | 100 | Ajuste o tamanho de Painel dos ajudantes. 100% mantém a escala original. |
| Texto lateral (%) | 100 | Ajuste o tamanho de Texto lateral. 100% mantém a escala original. |
| Marcas dos monstros (%) | 100 | Ajuste o tamanho de Marcas dos monstros. 100% mantém a escala original. |
| Painel do chefe (%) | 100 | Ajuste o tamanho de Painel do chefe. 100% mantém a escala original. |
| Dano do grupo (%) | 100 | Ajuste o tamanho de Dano do grupo. 100% mantém a escala original. |
| Nomes nas portas (%) | 100 | Ajuste o tamanho de Nomes nas portas. 100% mantém a escala original. |

### Ezekiel

| Opção | Padrão | Como funciona |
| --- | --- | --- |
| Vida do chefe | Sim | Mostra a porcentagem de vida do chefe desta sala. |
| Defesa do chefe | Sim | Mostra a defesa estimada do chefe desta sala. |
| Especiais no chefe | Sim | Mostra acertos e erros de especiais no chefe desta sala. |
| Vida dos ajudantes | Sim | Mostra a vida dos ajudantes desta sala. |
| Defesa dos ajudantes | Sim | Mostra a defesa dos ajudantes desta sala. |
| Especiais nos ajudantes | Sim | Mostra acertos e erros nos ajudantes desta sala. |

### Dagon'hai Trio

| Opção | Padrão | Como funciona |
| --- | --- | --- |
| Vida do chefe | Sim | Mostra a porcentagem de vida do chefe desta sala. |
| Defesa do chefe | Sim | Mostra a defesa estimada do chefe desta sala. |
| Especiais no chefe | Sim | Mostra acertos e erros de especiais no chefe desta sala. |
| Vida dos ajudantes | Sim | Mostra a vida dos ajudantes desta sala. |
| Defesa dos ajudantes | Sim | Mostra a defesa dos ajudantes desta sala. |
| Especiais nos ajudantes | Sim | Mostra acertos e erros nos ajudantes desta sala. |

### Dreadnoth

| Opção | Padrão | Como funciona |
| --- | --- | --- |
| Vida do chefe | Sim | Mostra a porcentagem de vida do chefe desta sala. |
| Defesa do chefe | Sim | Mostra a defesa estimada do chefe desta sala. |
| Especiais no chefe | Sim | Mostra acertos e erros de especiais no chefe desta sala. |
| Vida dos ajudantes | Sim | Mostra a vida dos ajudantes desta sala. |
| Defesa dos ajudantes | Não | Mostra a defesa dos ajudantes desta sala. |
| Especiais nos ajudantes | Não | Mostra acertos e erros nos ajudantes desta sala. |

### Xarth

| Opção | Padrão | Como funciona |
| --- | --- | --- |
| Vida do chefe | Sim | Mostra a porcentagem de vida do chefe desta sala. |
| Defesa do chefe | Sim | Mostra a defesa estimada do chefe desta sala. |
| Especiais no chefe | Sim | Mostra acertos e erros de especiais no chefe desta sala. |
| Vida dos ajudantes | Sim | Mostra a vida dos ajudantes desta sala. |
| Defesa dos ajudantes | Não | Mostra a defesa dos ajudantes desta sala. |
| Especiais nos ajudantes | Não | Mostra acertos e erros nos ajudantes desta sala. |

## Apoie o projeto

[![Buy me a coffee](https://img.shields.io/badge/Buy_me_a_coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=222222)](https://streamlabs.com/loxorion) &nbsp; [Twitch · Loxorion](https://www.twitch.tv/Loxorion) · [Site oficial · Loxorion.com](https://www.loxorion.com)

Obrigado por seguir o canal, se inscrever, dar sub na Twitch e contribuir com o projeto. Cada cafezinho me ajuda a dedicar mais tempo aos testes e aos guias da comunidade.

---

<sub>[Developed by Loxorion](https://github.com/Loxorion/TFA-QOL)</sub>
