# IAB Mob

App Android que compara os caminhos entre dois lugares e mostra o mais rápido, o mais barato e o mais verde.

- **Três respostas, um toque.** Carro, transporte público, bicicleta e a pé, comparados em tempo, distância e preço.
- **Escolha com consciência.** A opção verde prefere ir a pé ou de bicicleta quando dá até uma hora.
- **Abre sem configurar nada.** Sem a chave do Google Maps, o app mostra uma viagem de demonstração.
- **Conta só no aparelho.** A senha nunca é gravada, apenas um resumo que não volta a ser senha.
- **100% de cobertura.** As regras de rota, as contas e a conversa com o Google são testadas sem celular.

![A entrada, a opção mais rápida e a opção mais verde](docs/screen.jpg)

*Telas do modo de demonstração, com um mapa desenhado. Com a chave, o mapa é o do Google.*

## Arquitetura

As telas mostram um estado e avisam o que a pessoa tocou. Quem decide são os `ViewModel`, que falam com o mundo por interfaces pequenas.

```mermaid
flowchart LR
    subgraph ui
        Entrada[AccountScreen]
        Rotas[RoutesScreen]
        Resultados[ResultsScreen]
    end
    subgraph account
        AVM[AccountViewModel]
        Contas[Accounts]
    end
    subgraph trip
        TVM[TripViewModel]
        Portas{{PlaceFinder e Locator}}
        Demo[Demonstration]
    end
    subgraph route
        Regras[Goal: rápida, barata, verde]
        Busca{{RouteFinder}}
        Google[GoogleRoutes]
    end
    Entrada --> AVM --> Contas --> Arquivo[(DataStore)]
    Rotas --> TVM
    Resultados --> TVM
    TVM --> Regras
    TVM --> Portas
    TVM --> Busca
    Aparelho[DevicePlaces e DeviceLocator] -. implementa .-> Portas
    Google -. implementa .-> Busca
    Demo -. implementa .-> Portas
    Demo -. implementa .-> Busca
    Google --> API[(Google Routes API)]
```

| Pasta em `app/src/main/kotlin` | Conteúdo |
|---|---|
| `route` | Regras de rota, preços e a busca no Google. Kotlin puro, sem Android |
| `trip` | Estado da viagem e o modo de demonstração |
| `account` | Cadastro, entrada e senha protegida |
| `device` | Endereços e localização do aparelho |
| `ui` | Telas em Jetpack Compose e os dois mapas |

### Como cada opção é escolhida

| Opção | Compara | Vence |
|---|---|---|
| Mais rápida | Carro e transporte público | O menor tempo |
| Mais barata | Carro e transporte público | O menor preço: R$ 1,40 por km de carro ou R$ 4,40 por condução |
| Mais verde | A pé, bicicleta e transporte público | A pé em até 1 hora, depois bicicleta em até 1 hora, depois transporte público |

## Tecnologias

| Tecnologia | Uso |
|---|---|
| Kotlin 2.5 e coroutines | Linguagem e buscas ao mesmo tempo |
| Jetpack Compose e Material 3 | Telas |
| ViewModel e StateFlow | Estado das telas |
| Google Maps Compose | Mapa |
| Google Routes API e OkHttp | Rotas |
| DataStore | Contas no aparelho |
| JUnit, Robolectric e MockWebServer | Testes sem celular |
| Kover | Cobertura |
| Docker e GitHub Actions | Pacote do app e testes a cada envio |

## Rodar

Precisa apenas do Docker.

```bash
docker compose run --build --rm apk
```

O app aparece em `out/iabmob.apk`. Copie para o celular, ou arraste para um emulador, e abra. O primeiro build baixa uns 5 GB de ferramentas. Funciona a partir do Android 8.

### Com o mapa do Google

1. No Google Cloud, crie uma chave com acesso a `Maps SDK for Android` e `Routes API`, e só a elas.
2. Copie o arquivo de exemplo e preencha `MAPS_API_KEY`:

```bash
cp .env.example .env
```

3. Gere o pacote de novo com o mesmo comando.

### Sem Docker

Abra a pasta no Android Studio e rode. A chave, se houver, vai em `local.properties`, que não entra no Git:

```properties
MAPS_API_KEY=sua-chave
```

## Testes

```bash
docker compose build tests
```

Ou, com o SDK do Android instalado:

```bash
./gradlew check
```

Abaixo de 100% de cobertura, o comando falha. Ficam de fora da conta o que só desenha e o que só repassa uma chamada ao Android. As telas são testadas à parte, do cadastro aos resultados.

## Limites conhecidos

- O preço é uma estimativa com valores fixos. Não considera pedágio, trânsito nem integração entre conduções.
- A viagem de demonstração tem caminhos e tempos aproximados.
- As contas existem só no aparelho e não dá para recuperar a senha.
- O pacote é assinado com uma chave de testes, boa para instalar no próprio celular.
