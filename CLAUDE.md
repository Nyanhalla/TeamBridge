# TeamBridge — BentoBox Addon

**BentoBox:** 3.14.2 (API version compatible con 3.x)
**Plugin Minecraft:** Paper/Spigot 1.20.4+
**Java:** 21
**Repositorio:** Nyanhalla/TeamBridge

---

## Resumen

Addon de BentoBox que sincroniza el sistema de equipos de isla de BentoBox con plugins de equipos externos (Factions, KingdomsX, SimpleClans, McTeams, etc.).

Un equipo externo puede reclamar una isla de BentoBox, y la membresía de equipo se refleja automaticamente en ambos sistemas. Eventos bidireccionales mantienen todo sincronizado.

---

## Concepto

### El problema

BentoBox gestiona sus propios equipos de isla (owner, member, trusted, coop). Muchos servidores usan plugins de equipos externos (Factions, Kingdoms, SimpleClans) para funciones avanzadas de guerra, territorios y economía. **No se hablan entre sí.**

Resultado: dos sistemas de equipo distintos, miembros que no coinciden, conflictos de permisos, admins locos.

### La solucion

TeamBridge es un puente bidireccional:
- Eventos de equipo de BentoBox → sincronizan al plugin externo
- Eventos del plugin externo → sincronizan a BentoBox
- API para que otros addons consultuen miembros del equipo unifying
- Sistema de claiming: un equipo externo "reclama" una isla y hereda sus permisos

---

## Arquitectura

```
com.nyanhalla.teambridge/
├── TeamBridge.java                    # Main addon class
├── BridgeManager.java                 # Central coordinator
├── hooks/
│   ├── HookManager.java              # Manages all plugin hooks
│   ├── BentoBoxHook.java             # Hook into BentoBox events
│   ├── factionsuuid/
│   │   └── FactionsUUIDHook.java    # FactionsUUID integration
│   ├── kingdomsx/
│   │   └── KingdomsXHook.java       # KingdomsX integration
│   ├── simpleclans/
│   │   └── SimpleClansHook.java     # SimpleClans integration
│   ├── mcteams/
│   │   └── McTeamsHook.java         # McTeams integration
│   └── AbstractTeamHook.java        # Base class for team plugins
├── sync/
│   ├── SyncEngine.java              # Bidirectional sync logic
│   ├── SyncDirection.java           # TO_EXTERNAL | FROM_EXTERNAL | BIDIRECTIONAL
│   └── SyncEvent.java               # Wrapper for sync events
├── api/
│   ├── TeamBridgeAPI.java           # Public API for other addons
│   ├── UnifiedTeam.java              # Unified team representation
│   ├── events/
│   │   ├── TeamLinkedEvent.java     # Fired when a team links to an island
│   │   ├── TeamUnlinkedEvent.java   # Fired when link is broken
│   │   └── TeamSyncEvent.java       # Fired when sync occurs
│   └── callbacks/
│       └── TeamCallback.java         # Callback interface for async ops
├── commands/
│   ├── LinkCommand.java             # /tbridge link <island>
│   ├── UnlinkCommand.java           # /tbridge unlink
│   ├── InfoCommand.java             # /tbridge info
│   └── ReloadCommand.java           # /tbridge reload
├── listeners/
│   ├── BentoBoxTeamListener.java    # Listen to BentoBox team events
│   └── BentoBoxIslandListener.java  # Listen to island create/delete/reset
├── storage/
│   ├── LinkStore.java              # Persists island↔team links
│   └── YAMLLinkStore.java          # YAML implementation
└── utils/
    ├── DebugUtils.java             # Logging helpers
    └── MaterialUtils.java         # Material name resolution
```

---

## API de TeamBridge (para otros addons)

```java
// Obtener el equipo unificado de un jugador (cruza BentoBox + externo)
UnifiedTeam team = TeamBridgeAPI.getUnifiedTeam(player);

// Obtener todas las islas vinculadas a un equipo externo
Set<Island> islands = TeamBridgeAPI.getIslandsByExternalTeam(teamId);

// Vincular una isla a un equipo externo
TeamBridgeAPI.linkIsland(island, externalTeamId);

// Obtener el equipo externo asociado a una isla
Optional<ExternalTeamRef> ref = TeamBridgeAPI.getExternalTeam(island);

// Consultar si un jugador es miembro de la misma estructura de equipo
boolean sameTeam = TeamBridgeAPI.areInSameTeam(playerA, playerB);

// Escuchar eventos de sincronización
getServer().getPluginManager().registerEvents(new TeamSyncListener(), this);
```

---

## Modelo de datos

### LinkStore (YAML)

```yaml
# plugins/TeamBridge/links.yml
links:
  <island_uuid>:
    external-plugin: "factionsuuid"        # factionsuuid | kingdomsx | simpleclans | mcteams
    external-team-id: "clan_12345"
    external-team-name: "LosLobos"
    linked-at: 1714000000
    linked-by: "JugadorOwner"
    auto-sync: true                        # si la membresía se sincroniza automáticamente
  <island_uuid_2>:
    external-plugin: "kingdomsx"
    external-team-id: "kingdom_67890"
    external-team-name: "ReinoAzul"
    linked-at: 1714100000
    linked-by: "ReyAzul"
    auto-sync: true
```

---

## Configuracion

### config.yml

```yaml
# --- General ---
debug: false
auto-sync-on-join: true           # Sincronizar cuando jugador entra/sale de isla
auto-sync-on-link: true            # Sincronizar miembros al vincular
sync-delay-ticks: 5                # Ticks de delay para evitar race conditions

# --- Integraciones ---
# Habilitar/deshabilitar cada plugin (detección automática si está presente)
plugins:
  factionsuuid:
    enabled: true
    auto-link: false               # Crear link automáticamente al crear isla
    permission-override: false     # Permisos del equipo externo sobrepasan flags
  kingdomsx:
    enabled: true
    auto-link: false
    permission-override: true
  simpleclans:
    enabled: true
    auto-link: false
    permission-override: false
  mcteams:
    enabled: false
    auto-link: false
    permission-override: false

# --- Sync Settings ---
sync:
  # Qué hacer cuando alguien entra a la isla via BentoBox
  on-bento-team-join:
    add-to-external: true          # Añadir al equipo externo
    notify: false                  # Notificar al jugador
  # Qué hacer cuando alguien sale de la isla via BentoBox
  on-bento-team-leave:
    remove-from-external: true     # Retirar del equipo externo
    notify: false
  # Qué hacer cuando alguien entra a equipo externo
  on-external-team-join:
    add-to-bento-island: true     # Añadir a la isla vinculada
    set-rank: "MEMBER"             # Qué rango en BentoBox
  # Qué hacer cuando alguien sale de equipo externo
  on-external-team-leave:
    remove-from-bento-island: true # Retirar de la isla vinculada (si es member)
    notify: false

# --- Messages ---
messages:
  linked: "&a¡Isla vinculada al equipo &e{TEAM}&a!"
  unlinked: "&cIsla desvinculada del equipo."
  sync-complete: "&7Sincronización completada: &e{ADDED}&a añadidos, &c{REMOVED}&a eliminados."
  no-permission: "&cNo tienes permiso para hacer eso."
  external-not-found: "&cEquipo externo no encontrado."
```

---

## Hooks específicos

### FactionsUUID

```java
// Detectar si está presente
Bukkit.getPluginManager().getPlugin("FactionsUUID")

// Interfaz relevante:
// - FactionsAPI.getInstance().getPlayerFaction(UUID)
// - FactionsAPI.getInstance().getFactionMembers(String factionId)
// - Faction.onPlayerJoin() / onPlayerLeave()
// - IFPlayer.getRole() → OWNER | OFFICER | MEMBER

// Events disponibles:
// - FactionJoinEvent, FactionLeaveEvent
// - FactionCreateEvent, FactionDisbandEvent
```

### KingdomsX

```java
// Detectar: Bukkit.getPluginManager().getPlugin("KingdomsX")

// Interfaz relevante:
// - Kingdom.getMembers()
// - Kingdom.getOfficers()
// - Kingdom.getKing()
// - PlayerKingdomMixin.getKingdom()

// Events: KingdomJoinEvent, KingdomLeaveEvent, KingdomCreateEvent
```

### SimpleClans

```java
// Detectar: Bukkit.getPluginManager().getPlugin("SimpleClans")

// Interfaz relevante:
// - ClanManager.getClanPlayer(UUID)
// - Clan.getLeaderPuuids()
// - Clan.getAllMembers()

// Events: ClanPlayerJoinEvent, ClanPlayerLeaveEvent
```

### McTeams

```java
// Detectar: Bukkit.getPluginManager().getPlugin("McTeams")

// Interfaz:
// - TeamPlugin.getAPI().getPlayerTeam(UUID)
// - Team.getMembers()
```

---

## Eventos propios de TeamBridge

```java
// Fired cuando una isla se vincula a un equipo externo
TeamLinkedEvent event = new TeamLinkedEvent(island, externalPlugin, externalTeamId, player);

// Fired cuando se desvincula
TeamUnlinkedEvent event = new TeamUnlinkedEvent(island, player);

// Fired después de cada sincronización
TeamSyncEvent event = new TeamSyncEvent(island, addedPlayers, removedPlayers, source);
```

---

## Comandos

| Comando | Descripcion | Permiso |
|---------|-------------|---------|
| `/tbridge link [island]` | Vincular isla actual o especificada al equipo externo del jugador | `teambridge.command.link` |
| `/tbridge unlink` | Desvincular isla del equipo externo | `teambridge.command.unlink` |
| `/tbridge info [island]` | Ver información del link de una isla | `teambridge.command.info` |
| `/tbridge sync [island]` | Forzar sincronización manual | `teambridge.command.sync` |
| `/tbridge reload` | Recargar configuración | `teambridge.admin` |
| `/tbridge debug` | Toggle modo debug | `teambridge.admin` |

**Alias:** `/tb`, `/tbridge`

---

## Dependencias

```xml
<!-- BentoBox 3.14.2 -->
<dependency>
    <groupId>org.bentobox</groupId>
    <artifactId>bentobox</artifactId>
    <version>3.14.2</version>
    <scope>provided</scope>
</dependency>

<!-- Paper API -->
<dependency>
    <groupId>io.papermc.paper</groupId>
    <artifactId>paper-api</artifactId>
    <version>1.20.4-R0.1-SNAPSHOT</version>
    <scope>provided</scope>
</dependency>

<!-- Opcional: cada hook tiene su propio soft-depend -->
<dependency>
    <groupId>com.massivecraft</groupId>
    <artifactId>Factions</artifactId>
    <version>LATEST</version>
    <scope>provided</scope>
</dependency>
```

**plugin.yml:**
```yaml
name: TeamBridge
version: 1.0.0
main: com.nyanhalla.teambridge.TeamBridge
api-version: "1.20"
depend: BentoBox
softdepend:
  - FactionsUUID
  - KingdomsX
  - SimpleClans
  - McTeams

commands:
  tbridge:
    description: TeamBridge main command
    aliases: [tb]
    usage: /<command> <link|unlink|info|sync|reload>
```

---

## Plan de implementacion

### Fase 1: Core + Hook Framework (~1.5h)
- [ ] Estructura proyecto + pom.xml
- [ ] addon.yml + plugin.yml
- [ ] TeamBridge.java main class
- [ ] AbstractTeamHook + HookManager
- [ ] LinkStore + YAMLLinkStore
- [ ] BridgeManager
- [ ] Comandos base (/tb link, unlink, info)
- [ ] TeamBridgeAPI
- [ ] UnifiedTeam model

### Fase 2: BentoBox Hook (~1h)
- [ ] BentoBoxHook (registro de eventos)
- [ ] BentoBoxTeamListener
- [ ] BentoBoxIslandListener
- [ ] Eventos propios (TeamLinkedEvent, TeamUnlinkedEvent, TeamSyncEvent)
- [ ] SyncEngine básico

### Fase 3: Integraciones externas (~2h)
- [ ] FactionsUUIDHook (más usado)
- [ ] KingdomsXHook
- [ ] SimpleClansHook
- [ ] McTeamsHook
- [ ] Fallback "generic" hook para APIs no detectadas

### Fase 4: polish (~0.5h)
- [ ] DebugUtils + logging
- [ ] Permisos
- [ ] Mensajes i18n (locales)
- [ ] README.md

---

## Decisiones de diseño

1. **UnifiedTeam es la clave.** No importa si el jugador está en el equipo de Factions o en el de BentoBox — UnifiedTeam cruza ambos sistemas.

2. **Links son 1:1 entre isla y equipo externo.** Una isla → un equipo externo. Un equipo externo → varias islas (valido).

3. **Sincronización no destructiva.** Si alguien se sale del equipo externo, NO se elimina automáticamente de la isla si es owner. Solo miembros con rank bajo.

4. **Auto-detección de plugins.** TeamBridge detecta qué plugins de equipo están instalados y habilita/deshabilita hooks automáticamente.

5. **Modo debug completo.** Cada sync, cada evento, cada decisión de merge queda registrada.

---

## Compilacion

```bash
mvn clean package
# Output: target/TeamBridge-1.0.0.jar
# Instalar en plugins/BentoBox/addons/
```

## README.md esperado

```markdown
# TeamBridge

BentoBox addon que sincroniza equipos de isla con plugins externos.

## Características
- Sincronización bidireccional con FactionsUUID, KingdomsX, SimpleClans, McTeams
- API pública para otros addons
- Sistema de links 1-isla ↔ 1-equipo-externo
- Eventos propios para integraciones advanced

## Instalación
1. Instalar BentoBox 3.14.2+
2. Colocar JAR en `plugins/BentoBox/addons/`
3. Reiniciar servidor

## Permisos
- `teambridge.command.*` — todos los comandos
- `teambridge.admin` — reload y debug

## API
Ver [Wiki](https://github.com/Nyanhalla/TeamBridge/wiki/API)
```
