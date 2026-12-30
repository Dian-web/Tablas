# Rediseño ¡A Multiplicar! — Gemini (conversación «Rediseño de ¡A Multiplicar!», 30 dic 2026)

Dirección de arte: «Taller de Cartón y Fósforo». Juguete de madera/plástico grueso con biseles físicos + pantalla retro iluminada por chispas. Todo con peso, sombra dura sin difuminados y respuesta elástica al tacto. Prohibido: tarjetas blancas con sombras grises difuminadas y degradados genéricos.

## 1. Menú de inicio (inspirado en Minecraft Dungeons)
Base 360x800 dp vertical 9:16.
- Fondo vivo: escenario del último lugar desbloqueado, Ken Burns suave (escala 1.0→1.08, paneo ±12 dp, ciclo 18 s EaseInOutSine).
- Viñeta: gradiente #0D1117 35% arriba, transparente al centro, 65% abajo.
- Partículas: 14–18 chispas flotando hacia arriba, rombo/estrella 4 puntas #FFE066 y #72EFDD.
- Título «¡A MULTIPLICAR!»: «¡A» pequeño en sello circular rojo corbata #D62828 inclinado -6° con borde crema; «MULTIPLICAR!» en arco suave, Fredoka Bold/Titan One 44 sp, degradado dorado #FFF3B0→#FFB703→#E85D04, borde cacao #2B1B12 grueso, extrusión 3D dura 6 dp #7F2B00. Destellos parpadeando en M y !.
- Dian: grande (220x260 dp), tercio medio-bajo, saludando/sosteniendo chispa. Entrada: salto elástico desde abajo + encendido CRT (línea blanca que se abre). Idle: flotación ±4 dp, parpadeo pixel art, corbata balanceándose.
- Botones tipo bloque: radio 20 dp, borde #1E1815 3 dp, bisel inferior duro 6 dp sin blur, brillo especular superior. Principal AVENTURA esmeralda #2EC4B6→#1B998B, 84% ancho, 74 dp, icono play amarillo. Secundarios MAPA ámbar #F4A261→#E76F51 y RECOMPENSAS dorado #FFD166→#F4A200. AJUSTES engrane crema arriba a la derecha 52x52 dp pizarra cálida.
- Presionado: baja 5 dp, bisel a 1 dp, escala 0.97, clic de tecla de madera.
- Primeros 3 segundos: fondo zoom out, logo cae con rebote y chispas, Dian entra y enciende monitor con biiip-boop, botones en cascada, saludo de voz.

## 2. Sistema de diseño y paneles
Paleta: Crema CRT #F4EDE1, Oscuro Fósforo #161B22, Tinta Cacao #241914 (bordes/textos, nunca negro puro), Rojo Corbata #D62828, Dorado Chispa #FFC300/sombra #B07D00, Verde Acierto #38B000/#216B00, Coral Reintento #FF7B54/#B54524 (nunca rojo regañón).
Bordes #241914 3 dp (paneles 3.5). Sombras duras offset y=5–6 dp, 0 blur. Radios: paneles 24, botones 20, tarjetas 16–22, chips 12.
Tipografía: Fredoka Bold/Titan One títulos y números; Nunito ExtraBold apoyo/diálogos.
- Tarjeta de lugar: 82% x 156 dp, mini ventana de escenario izquierda 42% con costura punteada crema, derecha crema papel punteado, chip TABLA DEL X, nombre, indicadores Chispa y Corona de Jefe.
- Mapa del Reino: scroll vertical inverso (Bosque abajo, Reino del Diez arriba), camino sinuoso arena #E9C46A con borde cacao y guiones animados, nodos 76 dp (actual con pulso, completado anillo dorado con chispas, bloqueado piedra gris con candado), mini cabeza CRT de Dian junto al nodo actual.
- Panel de misión: pizarra CRT crema con pantalla #161B22 y operación gigante (× en dorado); zona central bandeja translúcida con grupos de puntitos del lugar, número bajo cada grupo y + entre grupos; respuestas cuadrícula 2x2 bloques gigantes. Correcto: verde, brinco, chispas, arpegio marimba. Incorrecto: coral, wiggle suave, no se bloquea, boing grave, Dian ilumina grupos.
- Barras: progreso cápsula dorada con chispa al final; vida del jefe degradado rojo con lag bar blanca que tarda 450 ms.
- Recompensas: estantes de madera con estrellas, 9 orbes chispa y cofres que saltan. Victoria: modal con cinta roja ¡CHISPA ENCENDIDA!, 3 estrellas cayendo en cascada, botones SIGUIENTE/MAPA. Pausa: overlay oscuro, tarjeta crema, SEGUIR/REINICIAR/SONIDO/SALIR.

## 3. Misiones por lugar (puntitos + «a sumado b veces»)
- Bosque de los Dúos (2): luciérnagas en frasquitos de 2 en 2; tocar frasco lo ilumina y cuenta en voz alta; acierto forma corazón de luz; Chispa Esmeralda.
- Aldea de las Tres Casas (3): casitas con 3 ventanas iluminadas; humo de estrellas al acertar; Chispa Ámbar.
- Puente de las Cuatro Torres (4): torres con 4 antorchas azules; puente levadizo baja por tramos; Chispa Zafiro.
- Playa de las Cinco Estrellas (5): estrellas de mar en grupitos de 5; ola las devuelve al mar; faro gira; Chispa Turquesa.
- Montaña de los Seis Picos (6): cabinas de teleférico con 6 cristales de sol; suben silbando; Chispa Glacial.
- Desierto de las Siete Dunas (7): palmeras con 7 gotas turquesas; flores del desierto al acertar; Chispa Solar.
- Ciudad de las Ocho Luces (8): tableros de 8 focos neón pixel art; letreros parpadean; Chispa Neón.
- Volcán de los Nueve Ríos (9): piedras de obsidiana con 9 cristales en cuadrícula 3x3; fuegos suaves; Chispa Rubí.
- Reino del Diez (10): banderines en ristras de 10; pétalos dorados; Chispa Suprema Arcoíris.

## 4. Batalla contra jefe (desbloqueada tras la misión)
Jefes amables: Don Búho Doble (2), Barón Chimenea gato (3), Caballero Tictac (4), Capitán Pinza-Feliz cangrejo (5), Yeti Algodón (6), Esfinge Siesta (7), DJ Pulpo-Neón (8), Dragón Chispa-Tibia (9), Gran Relojero Diez (10).
- Entrada: fondo oscurece 20%, jefe rebota desde arriba, cinta ¡JEFE DEL LUGAR!.
- Vida: 5–6 aciertos, corazones-escudo/segmentos con lag bar.
- Fases: 100–50% preguntas directas con puntitos si tarda >5 s; <50% jefe sorprendido con gotita de sudor, opciones con brillo dorado.
- Daño: Dian lanza chispa en curva Bézier 380 ms, hitstop 60 ms, jefe parpadea blanco y salta atrás, números de daño caricaturescos amarillos con borde cacao. Combo x3: Súper Brillo de Dian y más monedas.
- Fallo: jefe hace carita «¡uy, casi!», nunca ataca feo, baja combo, Dian ilumina puntitos.
- Temporizador sin estrés: anillo de energía turquesa alrededor de la chispa; si se llena, Dian regala pista visual, no se pierde.
- Victoria: jefe da vuelteretas, aplaude, mareado con estrellitas; cofre de jefe se abre con 3 toques, Corona del Lugar y monedas; mapa dibuja camino dorado al siguiente lugar y revienta su candado.

## 5. Diálogos de Dian (tono cálido, cómplice, hermano mayor, de tú)
Bienvenida: «¡Biiip! ¡Qué onda, campeón! ¿Listo para encender chispas hoy?» / «¡Mi pantalla se iluminó solo de verte! ¿A qué lugar viajamos?» / «¡Ajusta tu corbata invisible! Hoy el Reino de los Números nos necesita.»
Inicio de misión: «¡Ojo atento! Si contamos por grupitos, las tablas son pan comido.» / «Aquí tengo mis puntitos listos. ¡Vamos a resolver esto juntos!» / «Respira, mira bien los grupos… ¡y dale con todo!»
Felicitación (10+): «¡Boom! ¡Esa respuesta brilló más que mi monitor!» «¡Sí, sí, sí! ¡Mis píxeles están bailando de emoción!» «¡Órale! ¡Eso fue rápido y exacto!» «¡Chócalas! ¡Directo en el blanco!» «¡Increíble! Ya le agarraste el truco súper bien.» «¡Wepa! ¡Otra chispa más para nuestro equipo!» «¡Exacto! Sabía que podías hacerlo.» «¡Qué mente tan veloz! ¡Ni mi procesador te alcanza!» «¡Brutal! Contar en grupos te queda genial.» «¡Perfecto! ¡Sigue así y serás leyenda del Reino!» «¡Súper! Hasta mi corbata se movió de alegría.»
Ánimos al fallar (10+, cero regaños): «¡Casi, casi! Mira los puntitos, tú puedes.» «¡No pasa nada! Hasta las compus se equivocan. ¡Otra vez!» «¡Uy, por un pelito! Vamos a contar los grupos despacio.» «¡Buen intento! Escucha el ritmo y prueba otro bloque.» «¡Tranquilo! Equivocarse es parte de subir de nivel.» «¡Cerca! Fíjate cuántas veces se repite el grupito.» «¡Ánimo! Yo te ilumino la pista y lo volvemos a intentar.» «¡Nada de rendirse! Tu cerebro está entrenando.» «¡Uf, esa estuvo truculenta! Probemos con otro número.» «¡Tú tranquilo! Te espero aquí con una sonrisa pixelada.» «¡Vamos! Cuenta conmigo: un grupo, dos grupos… ¡tú lo tienes!»
Lore por lugar (3 líneas c/u): Bosque luciérnagas de dos en dos; Aldea ventanas en tríos; Puente cuatro antorchas por torre; Playa cincos y faro; Montaña seis cristales por cabina; Desierto siete gotas por palmera; Ciudad ocho focos neón; Volcán nueve en 3x3; Reino banderas de diez en diez.
Batalla: «¡Ahí viene el jefe! Tranquilo, que es buena onda… ¡a multiplicar!» / «¡Hora del duelo de chispas! Cada acierto le da un toque mágico.»
Victoria: «¡LO LOGRASTE! ¡Mira cómo brilla la chispa del lugar!» / «¡Biiip-hurra! ¡Eres oficialmente un héroe de las tablas!»
Despedida: «¡Qué gran aventura hoy! Descansa tus ojos, yo cuido las chispas.» / «¡Nos vemos pronto! Aquí estaré esperando en modo descanso.»
