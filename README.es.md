# TFA QOL

[English](README.md) · [Português](README.pt-BR.md) · [Español](README.es.md)

## Mapas de incursión

El radio de P1 y el mapa de tanque de Ezekiel empiezan activos en perfiles nuevos. Tus preferencias guardadas tienen prioridad. Las marcas manuales funcionan por separado.

| Opción | Qué muestra |
| --- | --- |
| Radio de Ocellus P1 | Referencia continua de alcance al estilo de Radius Markers, centrada en el NPC de P1. Por defecto cubre tres casillas desde el centro y excluye el área central de 3×3. Ajusta el radio de 2 a 8 casillas, el color, la opacidad de relleno y borde y el grosor de 1 a 4 px. Para ver solo el contorno, usa un relleno de 0%. Es una estimación visual que sigue visible entre ataques. |
| Espejo de Ocellus P2 | Las 60 casillas numeradas del espejo a la vez, con sus colores y números originales. |
| Ocultar espejo tras P2 | Activo por defecto. Con el mapa del espejo activado, las casillas aparecen solo mientras esté el jefe de P2. Desactiva para verlas durante toda la sala. |
| Tanque de Ezekiel | Las 29 casillas de tanque, DPS, reinicio y movimiento en la sala de Ezekiel. |
| Casillas de tanque de Ocellus | En P3, las marcas se alinean con la cara interior del jefe. El contorno y el texto desaparecen cuando cae la plataforma. |
| Esquinas de Void | Activado por defecto. Marca hasta tres esquinas con suelo visible y transitable por plataforma en P3, evitando charcos y huecos. |
| Incensarios | Resalta los incensarios disponibles con el nombre del dios. Saradomin en azul, Bandos en verde, Armadyl en dorado y Zaros en morado. Al usarlos desaparecen el contorno y el nombre. Ajusta el tamaño en Incensarios (%). |

Ajusta por separado el relleno y el borde de las casillas. Desactiva el texto para ocultar los nombres y números o ajusta la fuente de 9 a 22 px. Los dos mapas de Tile Packs se incluyen localmente. Si ves texto duplicado, desactiva los mapas repetidos en Tile Packs. TFA conserva los ajustes de otros complementos.

[Fuente de Tile Packs, mapas 90 y 94](https://github.com/TrevorMDev/tile-packs/blob/88e8839038fa007a6163975c6ee7e40caaa33971/src/main/resources/com/tilepacks/tilePacks.jsonc) · [Licencia BSD de dos cláusulas](src/main/resources/tfaassist/tile-packs-license.txt) · [Referencia de Radius Markers](https://runelite.net/plugin-hub/show/radius-markers)

### Comprobar el cambio

Con el complemento activo elige **Language / Idioma → Español**. La primera línea cambia a **Idioma**. Pasa el cursor sobre la siguiente opción para leer la ayuda. La preferencia se guarda en el perfil.

### Primera incursión

1. Busca **TFA QOL** en RuneLite, abre el engranaje y selecciona **Language / Idioma → Español**. Se conservan los nombres de jugadores, objetos y jefes del juego. Pulsa la firma del panel lateral para abrir el repositorio. En configuración, pasa el cursor sobre la firma para ver la URL.
2. Antes de entrar, reúne al equipo en la misma **RuneLite Party** y el mismo mundo. Entra en la misma incursión y activa **Daño del grupo**. Para compartir daño, cada participante necesita TFA QOL con esa opción activa o **DPS Counter**. Para enviar resultados de ataques especiales activa también **Special Attack Counter**.
3. Abre el icono lateral. Fuera de la incursión aparece un aviso para entrar. En el vestíbulo, **Nombres en puertas** identifica las puertas. En combate, consulta el estado del jefe y la lista de daño.

### Colocar los indicadores

| Modo de visualización | Uso |
| --- | --- |
| Personalizado | Elige **Posición de jefes** y **Posición de esbirros** por separado. Por ejemplo, coloca al jefe en pantalla y a los esbirros sobre sus cabezas. |
| Sobre el jefe | Sitúa los datos sobre los NPC. Aumenta **Altura sobre el monstruo** si tapan la barra de vida. |
| Todo en pantalla | Mantén Alt y arrastra los paneles móviles. Ajusta **Texto de daño** para leer los totales. |
| Panel lateral | Abre el panel lateral para consultar jefes y daño del equipo. La lista de jefes omite a los esbirros. |

En **Indicadores de monstruos**, activa **Estado de monstruos**. **Vida del monstruo** controla la vida, **Defensa del monstruo** muestra la defensa y **Especiales acertados** y **Especiales fallidos** separan aciertos y fallos. Abre la sección del encuentro y ajusta **Vida del jefe**, **Defensa del jefe** y **Especiales al jefe**. Los controles **Esbirros** aplican el mismo filtro a los esbirros. Reduce **Monstruos pequeños (%)** para ganar espacio. En **Escala de paneles (%)**, 100 mantiene el tamaño original. Ajusta cada panel por separado.

### Interpretar las cifras

- **Daño del grupo** suma el daño acumulado de los jugadores presentes en la Party y en la lista de la incursión. Dos golpes de 35 y 42 añaden 77. DPS Counter es una fuente de datos. La columna muestra el total. `--` indica que faltan datos. Al llegar tarde puedes ver un total parcial.
- **HP** es un porcentaje observado. Una defensa de `~150 (60%)` indica unos 150 puntos, el 60% del valor inicial. Coloca el cursor sobre un jefe con datos de defensa en el panel para consultar la estimación de Ralos y el límite mínimo.
- Un especial cargado de Ralos puede impactar dos veces. Un acierto y un fallo suman un acierto y muestran un aviso temporal de fallo. Solo el acierto reduce la estimación. Dos compañeros con ambos impactos acertados suman cuatro. Comprueba el objetivo y el mundo antes de comparar cifras.
- Si faltan datos, comprueba la party y la lista de la incursión en ambos clientes. Un jugador que no comparte datos puede quedar sin total. Al observar la partida, la precisión depende de los eventos disponibles.

### Marcas manuales

1. En **Marcas personales**, activa **Marcar casillas a mano** y elige **Saltar espejo** en **Etiqueta**. Selecciona la casilla tú mismo. Usa Shift + clic derecho donde aparezca **Walk here** y elige **Marcar casilla TFA**.
2. Para quitarla, repite el gesto y elige **Quitar marca TFA**. Para cambiar el texto, borra la marca, ajusta **Etiqueta** y vuelve a marcar. **Color de etiqueta** elige el color, **Opacidad interior (%)** ajusta el relleno, **Ver texto de marca** permite ocultar el texto y **Tamaño del texto** cambia su tamaño.
3. Al cambiar de escena se borran las marcas temporales. El panel abre directamente la incursión. Las notas anteriores se conservan en el perfil de RuneLite.

### Ejemplo para una pantalla pequeña

Elige el panel lateral. Para seguir solo la defensa y los aciertos del jefe, abre su sala, desactiva la vida del jefe y conserva la defensa y los especiales. Para volver a seguir a los esbirros, selecciona el modo personalizado y comprueba las tres casillas de esbirros en esa sala. En porcentajes de tamaño, 80 reduce una quinta parte y 120 aumenta una quinta parte. La opacidad controla la transparencia del color.

### Resolver problemas

| Síntoma | Comprobación |
| --- | --- |
| La defensa deja de bajar | Comprueba si el jefe alcanzó el mínimo. Un acierto aún puede registrarse en ese punto. |
| Veo daño pero faltan especiales | Comprueba Special Attack Counter en el cliente que envió el especial y activa los resultados de esa sala. |
| El panel aparece dos veces | Revisa los complementos activos y conserva una versión de TFA QOL. |
| La configuración difiere entre clientes | Comprueba el perfil. El Hub utiliza `tfaqol` y DEV utiliza `tfaassist`. Cada versión guarda sus propias opciones. |

### Datos y compilación

La Party transmite cifras de daño y una marca de objetivo jefe. El plugin también lee los informes de especiales y DPS de los miembros. La Party proporciona los nombres. La lista de la incursión filtra los participantes. Para compilar, usa Gradle 8 con un JDK compatible con Java 11 y ejecuta `gradle clean test jar` desde la raíz. El archivo queda en `build/libs/`.

## Referencia de opciones

### Opciones iniciales

| Opción | Valor inicial | Cómo funciona |
| --- | --- | --- |
| Idioma | English | Idioma del panel y los mensajes. |

### General

| Opción | Valor inicial | Cómo funciona |
| --- | --- | --- |
| Modo de visualización | Personalizado | Elige dónde ver los indicadores. En Personalizado puedes ajustar cada grupo. |
| Nombres en puertas | Sí | Muestra el nombre del jefe en cada entrada. |
| Daño del grupo | Sí | Suma el daño de los miembros de la Party en la incursión. Activa DPS Counter o TFA QOL en cada cliente. |
| Texto de daño | 13 | Cambia el tamaño de las cifras de daño y los nombres del grupo. |

### Marcas personales

| Opción | Valor inicial | Cómo funciona |
| --- | --- | --- |
| Marcar casillas a mano | No | Usa Shift y clic derecho para marcar o borrar. Las marcas duran hasta cambiar de escena. |
| Etiqueta | Saltar espejo | Elige la etiqueta de la próxima marca. Las anteriores conservan el texto. |
| Color de etiqueta | #71CEC0 | Ajusta el color del borde y del texto de las marcas manuales. |
| Opacidad interior (%) | 8 | Ajusta el relleno de las casillas marcadas a mano. |
| Ver texto de marca | Sí | Desactiva para mantener solo el borde y el relleno. |
| Tamaño del texto | 12 | Elige el tamaño de letra de las marcas personales. |

### Apariencia

| Opción | Valor inicial | Cómo funciona |
| --- | --- | --- |
| Opacidad del fondo (%) | 74 | El 0% oculta esta parte. El 100% aplica el color sólido. |

### Indicadores de monstruos

| Opción | Valor inicial | Cómo funciona |
| --- | --- | --- |
| Posición de esbirros | Sobre la cabeza | Elige dónde mostrar los datos de esbirros en el modo personalizado. |
| Estado de monstruos | Sí | Activa los indicadores de vida y defensa de los monstruos. |
| Posición de jefes | Sobre la cabeza | Muestra la vida y defensa sobre el jefe o en un panel móvil. |
| Vida del monstruo | Sí | Muestra la vida restante en porcentaje. |
| Defensa del monstruo | Sí | Muestra la defensa estimada y las reducciones observadas. |
| Especiales acertados | Sí | Cuenta aciertos de la Party en la incursión. Activa Special Attack Counter. Cada proyectil de Ralos que acierta cuenta una vez. |
| Especiales fallidos | Sí | Muestra brevemente los fallos en rojo. Los fallos conservan la defensa. |
| Tamaño de los iconos | 25 | Aumenta el valor para dar más espacio al indicador. |
| Texto de monstruos | 14 | Aumenta el valor para dar más espacio al indicador. |
| Monstruos pequeños (%) | 70 | Ajusta el tamaño de Monstruos pequeños. El 100% conserva la escala original. |
| Altura sobre el monstruo | 64 | Aumenta el valor para dar más espacio al indicador. |

### Archive Guardian

| Opción | Valor inicial | Cómo funciona |
| --- | --- | --- |
| Vida del jefe | Sí | Muestra el porcentaje de vida del jefe de esta sala. |
| Defensa del jefe | Sí | Muestra la defensa estimada del jefe de esta sala. |
| Especiales al jefe | Sí | Muestra aciertos y fallos de especiales contra el jefe de esta sala. |
| Vida de esbirros | Sí | Muestra la vida de los esbirros de esta sala. |
| Defensa de esbirros | No | Muestra la defensa de los esbirros de esta sala. |
| Especiales a esbirros | No | Muestra aciertos y fallos contra los esbirros de esta sala. |

### Bork and the Smorks

| Opción | Valor inicial | Cómo funciona |
| --- | --- | --- |
| Vida del jefe | Sí | Muestra el porcentaje de vida del jefe de esta sala. |
| Defensa del jefe | Sí | Muestra la defensa estimada del jefe de esta sala. |
| Especiales al jefe | Sí | Muestra aciertos y fallos de especiales contra el jefe de esta sala. |
| Vida de esbirros | Sí | Muestra la vida de los esbirros de esta sala. |
| Defensa de esbirros | Sí | Muestra la defensa de los esbirros de esta sala. |
| Especiales a esbirros | Sí | Muestra aciertos y fallos contra los esbirros de esta sala. |
| Vida de la torre | Sí | Muestra la vida de las torres. |
| Defensa de la torre | Sí | Muestra la defensa estimada de las torres. |
| Especiales en la torre | Sí | Separa aciertos y fallos de especiales contra las torres. |

### Moia

| Opción | Valor inicial | Cómo funciona |
| --- | --- | --- |
| Vida del jefe | Sí | Muestra el porcentaje de vida del jefe de esta sala. |
| Defensa del jefe | Sí | Muestra la defensa estimada del jefe de esta sala. |
| Especiales al jefe | Sí | Muestra aciertos y fallos de especiales contra el jefe de esta sala. |
| Vida de esbirros | Sí | Muestra la vida de los esbirros de esta sala. |
| Defensa de esbirros | No | Muestra la defensa de los esbirros de esta sala. |
| Especiales a esbirros | No | Muestra aciertos y fallos contra los esbirros de esta sala. |

### Ocellus

| Opción | Valor inicial | Cómo funciona |
| --- | --- | --- |
| Vida del jefe | Sí | Muestra el porcentaje de vida del jefe de esta sala. |
| Defensa del jefe | Sí | Muestra la defensa estimada del jefe de esta sala. |
| Especiales al jefe | Sí | Muestra aciertos y fallos de especiales contra el jefe de esta sala. |
| Vida de esbirros | Sí | Muestra la vida de los esbirros de esta sala. |
| Defensa de esbirros | No | Muestra la defensa de los esbirros de esta sala. |
| Especiales a esbirros | No | Muestra aciertos y fallos contra los esbirros de esta sala. |

### Escala de paneles (%)

| Opción | Valor inicial | Cómo funciona |
| --- | --- | --- |
| Panel de esbirros (%) | 100 | Ajusta el tamaño de Panel de esbirros. El 100% conserva la escala original. |
| Texto lateral (%) | 100 | Ajusta el tamaño de Texto lateral. El 100% conserva la escala original. |
| Marcas de monstruos (%) | 100 | Ajusta el tamaño de Marcas de monstruos. El 100% conserva la escala original. |
| Panel del jefe (%) | 100 | Ajusta el tamaño de Panel del jefe. El 100% conserva la escala original. |
| Daño del grupo (%) | 100 | Ajusta el tamaño de Daño del grupo. El 100% conserva la escala original. |
| Nombres en puertas (%) | 100 | Ajusta el tamaño de Nombres en puertas. El 100% conserva la escala original. |

### Ezekiel

| Opción | Valor inicial | Cómo funciona |
| --- | --- | --- |
| Vida del jefe | Sí | Muestra el porcentaje de vida del jefe de esta sala. |
| Defensa del jefe | Sí | Muestra la defensa estimada del jefe de esta sala. |
| Especiales al jefe | Sí | Muestra aciertos y fallos de especiales contra el jefe de esta sala. |
| Vida de esbirros | Sí | Muestra la vida de los esbirros de esta sala. |
| Defensa de esbirros | Sí | Muestra la defensa de los esbirros de esta sala. |
| Especiales a esbirros | Sí | Muestra aciertos y fallos contra los esbirros de esta sala. |

### Dagon'hai Trio

| Opción | Valor inicial | Cómo funciona |
| --- | --- | --- |
| Vida del jefe | Sí | Muestra el porcentaje de vida del jefe de esta sala. |
| Defensa del jefe | Sí | Muestra la defensa estimada del jefe de esta sala. |
| Especiales al jefe | Sí | Muestra aciertos y fallos de especiales contra el jefe de esta sala. |
| Vida de esbirros | Sí | Muestra la vida de los esbirros de esta sala. |
| Defensa de esbirros | Sí | Muestra la defensa de los esbirros de esta sala. |
| Especiales a esbirros | Sí | Muestra aciertos y fallos contra los esbirros de esta sala. |

### Dreadnoth

| Opción | Valor inicial | Cómo funciona |
| --- | --- | --- |
| Vida del jefe | Sí | Muestra el porcentaje de vida del jefe de esta sala. |
| Defensa del jefe | Sí | Muestra la defensa estimada del jefe de esta sala. |
| Especiales al jefe | Sí | Muestra aciertos y fallos de especiales contra el jefe de esta sala. |
| Vida de esbirros | Sí | Muestra la vida de los esbirros de esta sala. |
| Defensa de esbirros | No | Muestra la defensa de los esbirros de esta sala. |
| Especiales a esbirros | No | Muestra aciertos y fallos contra los esbirros de esta sala. |

### Xarth

| Opción | Valor inicial | Cómo funciona |
| --- | --- | --- |
| Vida del jefe | Sí | Muestra el porcentaje de vida del jefe de esta sala. |
| Defensa del jefe | Sí | Muestra la defensa estimada del jefe de esta sala. |
| Especiales al jefe | Sí | Muestra aciertos y fallos de especiales contra el jefe de esta sala. |
| Vida de esbirros | Sí | Muestra la vida de los esbirros de esta sala. |
| Defensa de esbirros | No | Muestra la defensa de los esbirros de esta sala. |
| Especiales a esbirros | No | Muestra aciertos y fallos contra los esbirros de esta sala. |

## Apoya el proyecto

[![Buy me a coffee](https://img.shields.io/badge/Buy_me_a_coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=222222)](https://streamlabs.com/loxorion) &nbsp; [Twitch · Loxorion](https://www.twitch.tv/Loxorion) · [Sitio oficial · Loxorion.com](https://www.loxorion.com)

Gracias por seguir el canal, suscribirte, regalar subs en Twitch y contribuir al proyecto. Cada café me ayuda a dedicar más tiempo a las pruebas y a mejorar estas guías.

---

<sub>[Developed by Loxorion](https://github.com/Loxorion/TFA-QOL)</sub>
