# Super Mario Bros – Pantalla 1 (JavaFX)

Recreació de la primera pantalla de **Super Mario Bros** feta amb **JavaFX** i Gradle. El projecte separa la lògica del joc (`domain`) de la interfície (`controller`, `application`, FXML i CSS).

![Captura de pantalla del joc](images/superMr_JavaFX.png)

## Funcionalitats

- Mario controlable amb acceleració, gravetat i salt.
- Món amb plataformes, monedes i bandera de final de nivell.
- Enemics **Goomba** que patrullen a terra o damunt de plataformes i es poden eliminar trepitjant-los.
- Puntuació (100 punts per moneda, 200 per enemic), 3 vides i un breu període d'invulnerabilitat després de perdre'n una.
- Estats de partida: en joc, victòria en tocar la bandera i *game over* en quedar-se sense vides.
- Càmera horitzontal que segueix el jugador i bucle de simulació a 60 Hz.

## Controls

| Tecla | Acció |
| --- | --- |
| `←` / `A` | Moure a l'esquerra |
| `→` / `D` | Moure a la dreta |
| `↑` / `W` / `Espai` | Saltar |
| `R` | Reiniciar la partida |

També hi ha un botó a la pantalla per reiniciar-la.

## Requisits

- **JDK 17** (el codi compila amb `sourceCompatibility` 11, però JavaFX 17 necessita una versió recent del JDK).
- Gradle no cal instal·lar-lo: s'utilitza el wrapper inclòs (`./gradlew`).

## Com executar-lo

```bash
./gradlew run
```

A Windows:

```bat
gradlew.bat run
```

## Com executar les proves

```bash
./gradlew test
```

Les proves (JUnit 5) cobreixen `Game`, `World`, `Player` i `Goomba`.

## Estructura del projecte

```
src/
├── main/
│   ├── java/
│   │   ├── application/   # Launcher i Main (Application JavaFX)
│   │   ├── controller/    # CPrincipal: entrada de teclat, bucle i dibuix
│   │   └── domain/        # Game, World, Player, Goomba, Coin, Platform, Rect, Constants
│   └── resources/
│       ├── fxml/FPrincipal.fxml
│       └── styles/principal.css
└── test/java/domain/      # Proves JUnit 5
```

## Llicència

Aquest projecte es distribueix sota la llicència **MIT**. Consulta el fitxer [LICENSE](LICENSE) per als detalls.
