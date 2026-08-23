# Python Scoped Colors

Plugin do PyCharm que adiciona `TextAttributesKey` para construções Python que o PyCharm não distingue por padrão. Com ele, o editor passa a colorir separadamente:

| Categoria | Exemplo |
|---|---|
| Instance field | `self.foo`, `obj.prop` |
| Static field | `Class.attr`, variável de classe |
| Module constant | `ALL_UPPER = 42` |
| Global variable | variável de escopo de módulo |
| Builtin class | `dict`, `list`, `str`, `Exception` |

As cores são totalmente customizáveis em **Settings → Editor → Color Scheme → Python Scoped**.

---

## Pré-requisitos

- **JDK 21** (o build usa `jvmToolchain(21)`)
- **PyCharm 2025.3+** (`sinceBuild = 253`) instalado localmente
- macOS: o build aponta para `/Applications/PyCharm.app`

> Em Linux/Windows, ajuste o caminho em [`build.gradle.kts`](build.gradle.kts):
>
> ```kotlin
> dependencies {
>     intellijPlatform {
>         local("/caminho/para/sua/instalacao/PyCharm")
>         bundledPlugin("PythonCore")
>         instrumentationTools()
>     }
> }
> ```

---

## Como rodar de novo

### 1. Clonar e entrar no projeto

```bash
git clone git@github.com:kauelima21/pycharm-py-scoped-colors.git
cd pycharm-py-scoped-colors
```

### 2. Testar num PyCharm sandbox (não afeta sua IDE)

```bash
./gradlew runIde
```

Abre uma instância isolada do PyCharm com o plugin já carregado. Ideal para iterar nas cores sem sujar seu ambiente.

### 3. Gerar o plugin (.zip distribuível)

```bash
./gradlew buildPlugin
```

Saída:

```
build/distributions/pycharm-py-scoped-colors-<versão>.zip
```

Para forçar um build limpo:

```bash
./gradlew clean buildPlugin
```

---

## Como instalar no seu PyCharm

1. Rode `./gradlew buildPlugin`
2. No PyCharm: **Settings → Plugins**
3. Clique no ícone de engrenagem (⚙) → **Install Plugin from Disk…**
4. Selecione `build/distributions/pycharm-py-scoped-colors-<versão>.zip`
5. **Restart IDE**

Após reiniciar, abra qualquer arquivo `.py` — as novas categorias já estarão coloridas.

---

## Como o tema é gerado

O plugin traz cores padrão via `additionalTextAttributes`, declarado em [`src/main/resources/META-INF/plugin.xml`](src/main/resources/META-INF/plugin.xml):

```xml
<additionalTextAttributes scheme="Default"  file="colorSchemes/PyScopedDefault.xml"/>
<additionalTextAttributes scheme="Darcula" file="colorSchemes/PyScopedDarcula.xml"/>
```

Cada arquivo mapeia uma chave para foreground e estilo de fonte:

```xml
<option name="PY_SCOPED.INSTANCE_FIELD">
    <value>
        <option name="FOREGROUND" value="98C379"/>
    </value>
</option>
```

`FONT_TYPE`: `0` normal · `1` negrito · `2` itálico · `3` negrito+itálico.

### Editar as cores

**Opção A — no próprio PyCharm (rápido, só pra você):**
**Settings → Editor → Color Scheme → Python Scoped**, ajuste e salve o scheme.

**Opção B — no código (vira o padrão do plugin):**
1. Edite `src/main/resources/colorSchemes/PyScopedDefault.xml` (temas claros) e/ou `PyScopedDarcula.xml` (temas escuros)
2. `./gradlew runIde` para conferir
3. `./gradlew buildPlugin` e reinstale

> As cores dos XMLs só valem como **padrão inicial**. Se você já salvou um scheme customizado, o PyCharm mantém o seu — use a Opção A ou resete a categoria em Color Scheme.

---

## Estrutura

```
src/main/kotlin/io/kaue/pyscopedcolors/
├── PyScopedColors.kt          # define as TextAttributesKey
├── PyScopedAnnotator.kt       # resolve o PSI e aplica a key certa
└── PyScopedColorSettings.kt   # página em Settings → Color Scheme
src/main/resources/
├── META-INF/plugin.xml        # descriptor do plugin
└── colorSchemes/
    ├── PyScopedDefault.xml    # cores padrão (tema claro)
    └── PyScopedDarcula.xml    # cores padrão (tema escuro)
```

---

## Troubleshooting

| Problema | Causa provável | Solução |
|---|---|---|
| `Cannot find IDE at /Applications/PyCharm.app` | PyCharm em outro caminho | Ajuste `local(...)` no `build.gradle.kts` |
| Plugin não aparece após instalar | IDE não reiniciada | **Restart IDE** |
| Cores não mudaram após rebuild | Scheme customizado já salvo | Ajuste manualmente em Color Scheme → Python Scoped |
| `Unsupported class file major version` | JDK errado | Use JDK 21 (`java -version`) |
