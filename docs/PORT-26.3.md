# NeoForge 26.3

Minecraft 26.3, NeoForge 26.3.0.101 and Java 25. The version remains 3.6.2+26.3-port.6. The baseline is 85a6de3aec4633f00b86d94d3e8d0e0bc3f7340b, including the committed secret-nest discovery fix. Shared sources, original art, gameplay values and stable content IDs are retained.

| System | Native implementation | Status and evidence |
|---|---|---|
| Item and energy storage | Owned ItemAccess/EnergyAccess machine views, native transactional capability adapters and journals | Adapted; commit, abort, nested rollback, limits, side filters and simulation checks pass |
| Inventory saves | Items/Size with registry-aware stacks and existing integer energy tags | Adapted; size, empty slots, count, names and components round-trip |
| Menus | Native StackCopySlot with explicit writes to machine storage | Adapted; remaining stack counts are conserved |
| Fuel and composting | Native cooking-fuel and compostable components | Adapted; coal, wooden fuels and one compost layer for each bundled bee type checked |
| World generation | Feature registry/codecs, native block states, tree soil providers and offset placements | Adapted; core data loads and a decoded nest feature places its configured species |
| Advancements and loot | Native predicates, ordered modifiers and block loot paths | Adapted; all required recipes load, slabs drop correctly, Silk Touch retains species and both charged cells retain energy |
| Rendering and optional viewers | Native pose rotations, menu accessors and target dependency pins | Compiles; connected client and optional third-party profiles remain unverified |

The required suite has twelve owned checks plus one vanilla test. A separate Genetic Industry fixture also exercises shared bee processing and multiblocks. Verification code and its resources belong to separate source sets and are excluded from ordinary jars. The combined dedicated-server result, exact source revision and SHA-256 are recorded beside each accepted artifact.

Use mcTarget=26.3 for build and runGameTestServer. Other 26.x targets retain their shared sources and their own overlays. Native storage adapters live in this mod's package; none replace platform classes. Addons for 26.3 must compile against this target's jar.

The three items in the bundled bee tag retain their prior composting value through native components. A pack that adds other items to that tag must assign their native compostable component as well. Optional external world-generation profiles have not been exercised. No installation or publication is implied by these checks.
