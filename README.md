# Tema 8 - Toolbar, NavigationView y Fragments UTEQ

Aplicación Android desarrollada en **Kotlin** que usa **una sola Activity** con un **menú lateral** (`NavigationView` dentro de un `DrawerLayout`), una **barra superior** (`MaterialToolbar`) y varias pantallas intercambiables mediante **Fragments** y el componente **Navigation** (`NavHostFragment` + `nav_graph.xml`). El menú tiene 7 destinos principales; desde **Clientes** se abre un **Detalle**, y desde **Revistas UTEQ** se navega por las **revistas**, sus **ediciones** y sus **artículos científicos**, consultados al servicio web de `revistas.uteq.edu.ec` con **Volley**. Las portadas se cargan con **Glide**.

<!-- Agregar las capturas en la carpeta capturas/ con estos nombres -->
<p align="center">
  <img src="capturas/menu.png" width="200" alt="Menú lateral">
  <img src="capturas/clientes.png" width="200" alt="Clientes">
  <img src="capturas/detalle.png" width="200" alt="Detalle del cliente">
</p>
<p align="center">
  <img src="capturas/revistas.png" width="200" alt="Revistas UTEQ">
  <img src="capturas/ediciones.png" width="200" alt="Ediciones">
  <img src="capturas/articulos.png" width="200" alt="Artículos científicos">
</p>

## Pantallas

### 1. Contenedor principal (`MainActivity`)

Archivo de diseño: `activity_main.xml` · Es la **única Activity** de la app; el menú lateral y la barra permanecen y solo cambia el contenido del `NavHostFragment`.

| Elemento | Componente | Descripción |
|---|---|---|
| Contenedor raíz | `DrawerLayout` | Abre y cierra el panel lateral; tiene dos hijos directos |
| Contenido principal | `LinearLayout` | Vertical, con id `main_content`; contiene la barra y el contenedor de fragments |
| Barra superior | `MaterialToolbar` | Muestra el título del destino actual y el ícono ☰ o la flecha ← |
| Contenedor de pantallas | `FragmentContainerView` | `NavHostFragment` con `app:navGraph="@navigation/nav_graph"` y `defaultNavHost="true"`; ocupa el espacio restante con `layout_weight="1"` |
| Menú lateral | `NavigationView` | Con `layout_gravity="start"`, `headerLayout="@layout/nav_header"` y `menu="@menu/drawer_menu"` |
| Acción de la barra | `toolbar_menu.xml` | Opción "Información" en el menú de tres puntos; muestra un `Toast` "Mi App" |

### 2. Cabecera del menú (`nav_header.xml`)

| Elemento | Componente | Descripción |
|---|---|---|
| Fondo institucional | `ImageView` | Imagen `header_uteq` de 200dp de alto con `scaleType="centerCrop"` |
| Nombre | `TextView` | Texto "Diego García" en blanco y negrita, en la parte inferior izquierda |
| Foto de perfil | `CircleImageView` | Imagen `me` circular con borde negro, sobre el nombre (`marginBottom="50dp"`) |

### 3. Menú lateral (`drawer_menu.xml`)

Un `group` con `checkableBehavior="single"` para resaltar la opción actual. El **id de cada ítem es el mismo id del destino** en `nav_graph.xml`, por eso `NavigationUI` abre el fragment sin programar los clics.

| Opción | Ícono | Destino (`id`) | Fragment |
|---|---|---|---|
| Inicio | `ic_home` | `homeFragment` | `HomeFragment` |
| Clientes | `ic_person` | `clientesFragment` | `ClientesFragment` |
| Productos | `ic_inventory` | `productosFragment` | `ProductosFragment` |
| Noticias UTEQ | `ic_noticias` | `noticiasFragment` | `NoticiasFragment` |
| Revistas UTEQ | `ic_revistas` | `revistasFragment` | `RevistasFragment` |
| Videos UTEQ | `ic_videos` | `videosFragment` | `VideosFragment` |
| TikTok UTEQ | `ic_tiktok` | `tiktokFragment` | `TikTokFragment` |

### 4. Fragments informativos (`HomeFragment`, `ProductosFragment`, `NoticiasFragment`, `VideosFragment`, `TikTokFragment`)

Archivos de diseño: `fragment_home.xml`, `fragment_productos.xml`, `fragment_noticias.xml`, `fragment_videos.xml`, `fragment_tiktok.xml` · Cada clase vincula su layout en el constructor, por ejemplo `class HomeFragment : Fragment(R.layout.fragment_home)`.

| Elemento | Componente | Descripción |
|---|---|---|
| Título de la sección | `TextView` | Texto centrado con `gravity="center"` y `textAlignment="center"` (por ejemplo "INICIO", "PRODUCTOS", "NOTICIAS UTEQ") |

**Inicio** es el `startDestination`: es la primera pantalla que se muestra al abrir la app.

### 5. Clientes y Detalle del cliente (`ClientesFragment` → `DetalleFragment`)

Archivos de diseño: `fragment_clientes.xml` y `fragment_detalle.xml` · Acción del grafo: `action_clientes_to_detalle`.

| Elemento | Componente | Descripción |
|---|---|---|
| Contenedor | `LinearLayout` | Vertical y con `gravity="center"`; centra el texto y el botón como un grupo |
| Título | `TextView` | Texto "CLIENTES" |
| Botón | `MaterialButton` | `btn_detalle`, texto "Ver Detalles"; llama a `findNavController().navigate(R.id.action_clientes_to_detalle)` |
| Detalle | `TextView` | Texto centrado "Detalle del Cliente"; la barra muestra la flecha ← para volver |

### 6. Revistas UTEQ (`RevistasFragment` → `IssuesFragment` → `PubsFragment`)

Las tres pantallas comparten el diseño `fragment_lista.xml` (un `TextView` de estado y un `RecyclerView`) y consultan el servicio web `https://revistas.uteq.edu.ec/ws/`. El id seleccionado se envía al siguiente fragment con `bundleOf(...)`.

| Pantalla | Endpoint | Elemento de la lista | Envía al siguiente |
|---|---|---|---|
| Revistas UTEQ | `journals.php` | `item_revista.xml` | `journal_id` (acción `action_revistas_to_issues`) |
| Ediciones | `issues.php?j_id=` | `item_issue.xml` | `issue_id` (acción `action_issues_to_pubs`) |
| Artículos científicos | `pubs.php?i_id=` | `item_pub.xml` | — |

| Elemento | Componente | Descripción |
|---|---|---|
| Estado de la carga | `TextView` | "Cargando…", el número de resultados o el mensaje de error; al tocarlo vuelve a consultar |
| Lista | `RecyclerView` | Con `LinearLayoutManager` y su adaptador (`RevistaAdapter`, `IssueAdapter`, `PublicacionAdapter`) |
| Tarjeta | `MaterialCardView` | Bordes redondeados de 14dp, borde verde claro y fondo blanco |
| Portada (revista y edición) | `ImageView` | Lado **izquierdo**, cargada con Glide |
| Revista | `TextView` | Sigla en verde, nombre en negrita, descripción en 2 líneas y "Ver ediciones ›" |
| Edición | `TextView` | Título, "Vol. · Núm. · Año", fecha de publicación, DOI y "Ver artículos ›" |
| Artículo | `TextView` | Sección, título en negrita, autores, fecha y DOI; al tocarlo muestra el **resumen** en un `AlertDialog` |
| Botón PDF | `MaterialButton` | Descarga el artículo con `DownloadManager` (`/article/view/` → `/article/download/`) |
| Botón HTML | `MaterialButton` | Abre el artículo en `HtmlActivity`, un `WebView` dentro de la app |

## Navegación

| Interacción | Comportamiento |
|---|---|
| Abrir la app | Se muestra **Inicio** automáticamente (`startDestination`) |
| Ícono ☰ | Abre el menú lateral en los 7 destinos principales (`AppBarConfiguration`) |
| Opción del menú | Cambia el fragment, el título de la barra (`android:label`) y la opción resaltada |
| Clientes → Detalle | Detalle se agrega a la pila y la barra muestra la flecha ← (Up) |
| Revistas → Ediciones → Artículos | Cada pantalla se agrega a la pila; ← o Atrás regresan una por una |
| Atrás con el menú abierto | Primero cierra el menú lateral (`OnBackPressedCallback`) |

## Estructura del proyecto

```
com.example.navview_11/
├── MainActivity.kt            # DrawerLayout, Toolbar, NavController y NavigationUI
├── HomeFragment.kt
├── ClientesFragment.kt        # Botón que navega a Detalle
├── DetalleFragment.kt
├── ProductosFragment.kt
├── NoticiasFragment.kt
├── VideosFragment.kt
├── TikTokFragment.kt
├── RevistasFragment.kt        # Lista de revistas (journals.php)
├── IssuesFragment.kt          # Ediciones de una revista (issues.php)
├── PubsFragment.kt            # Artículos de una edición (pubs.php)
├── HtmlActivity.kt            # WebView para ver el artículo en HTML
├── Enlaces.kt                 # Valida URLs y descarga el PDF
├── api/
│   └── Api.kt                 # Cola de Volley y mensajes de error
├── adapters/
│   ├── RevistaAdapter.kt
│   ├── IssueAdapter.kt
│   └── PublicacionAdapter.kt
└── models/
    ├── Revista.kt
    ├── Issue.kt
    └── Publicacion.kt

res/
├── layout/        # activity_main, nav_header, fragment_*, fragment_lista, item_revista, item_issue, item_pub
├── menu/          # drawer_menu.xml, toolbar_menu.xml
├── navigation/    # nav_graph.xml
└── drawable/      # header_uteq, me, ic_home, ic_person, ic_inventory, ic_noticias, ic_revistas, ic_videos, ic_tiktok
```

## Detalles técnicos

- **Lenguaje**: Kotlin.
- **Tema**: `Theme.Material3.DayNight.NoActionBar`, para no tener dos barras superiores; la barra se define en el layout con `MaterialToolbar`.
- **Librerías**:
  - `androidx.drawerlayout:drawerlayout:1.2.0`
  - `androidx.navigation:navigation-fragment:2.10.2` y `navigation-ui:2.10.2`
  - `de.hdodenhof:circleimageview:3.1.0` (foto circular de la cabecera)
  - `androidx.recyclerview:recyclerview:1.4.0`
  - `com.android.volley:volley:1.2.1` (consultas al servicio web)
  - `com.github.bumptech.glide:glide:5.0.10` (portadas)
- **Navigation Graph**: `nav_graph.xml` define los destinos, sus títulos (`android:label`), la pantalla inicial (`startDestination="@id/homeFragment"`) y las acciones `action_clientes_to_detalle`, `action_revistas_to_issues` y `action_issues_to_pubs`.
- **NavigationUI**: `AppBarConfiguration(setOf(...7 destinos...), drawer)` y `NavigationUI.setupWithNavController(...)` conectan la `MaterialToolbar` y el `NavigationView` con el `NavController`; así se actualiza el título, la opción seleccionada y el ícono ☰ / ←.
- **Botón Atrás**: `OnBackPressedDispatcher` con un `OnBackPressedCallback` que se habilita solo mientras el menú está abierto (`onDrawerSlide` / `onDrawerClosed`), en lugar del método obsoleto `onBackPressed()`.
- **Edge-to-edge**: `enableEdgeToEdge()` y `ViewCompat.setOnApplyWindowInsetsListener` sobre `main_content` para que las barras del sistema no tapen el contenido.
- **Consultas**: `StringRequest` de Volley convertido a `JSONArray`, con `DefaultRetryPolicy(12000, 1, 1f)`; cada petición lleva el fragment como `tag` y se cancela en `onDestroyView()`. Los errores (sin conexión, tiempo agotado, error del servidor) se muestran en el `TextView` de estado.
- **Modelos**: `data class` con una función `desde(JSONObject)` que lee los campos con `optString(...)`; los autores se unen con `joinToString` y los enlaces PDF/HTML se toman del arreglo `galeys`.
- **Seguridad de enlaces**: `Enlaces.seguro()` solo acepta URLs `https` de `revistas.uteq.edu.ec`; `HtmlActivity` desactiva JavaScript y el acceso a archivos del `WebView` y bloquea la navegación a otros dominios.
- **Permisos**: `android.permission.INTERNET` en el `AndroidManifest.xml`.
- **Pantalla de inicio**: `MainActivity` tiene el `intent-filter` con `MAIN` y `LAUNCHER`; `HtmlActivity` se declara con `exported="false"`.
- **SDK**: mínimo 30 (Android 11), objetivo 37.
