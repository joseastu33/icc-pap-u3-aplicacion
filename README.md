## Explicación Modificaciones

## 1) v3.0.2: Conversión Cuadrado → Triangulo y viceversa

Esta modificacion consta de un botòn independiente llamado `Triangulos` el cual recibe
un listener para activar el efecto de la transformaciòn. Inicialmente se encuentra en
`objetivoTransformacion = 1f` lo cual significarà para el programa una indicaciòn
que las figuras deberan transformarse, se uso odos estados en este caso siendo `1f` la transformacion
a triangulo y `0f` la transformacion de vuelta a cuadrado gracias a otro boton `Vuelta cuadrados`. Este valor
es lo que principalmente le da a la transformacion ese sentido de animacion progresiva, mediante `progresoTransformacion` se indica cuanto avanzò el cambio. Lo que se hace es basicamente calcular las posiciones
tanto de cuadrados como de triàngulos para luego calcular las posiciones intermedias mediante 
`(xTriangulo[i]-xCuadrado[i]) * progresoTransformacion` lo cual sirve para denotar que en 0 se comienza
la transformacion, en 0.5 deja de ser cuadrado para ser un polígono de cuatro vértices (no cuadrado) y en 1 es totalmente triangulo.

## 2) v3.0.3: Cambios en el background: efecto disco
Aprovechando el patrón decorator para añadir modificaciones a una velocidad normal que fuimos implementando
en clases. Se implementó un fondo dinámico que cambia de colores durante la carrera, donde el usuario puede
activarlo y desactivarlo mediante un boton que tiendne a cambiar segun su estado, llamado `Disco` y `Undisco` 
(al igual que un interruptor), cabe resaltar que no son dos botones, es uno solo. El patrón state es aprovechado 
por una variable booleana llamada `discoActivo`con `true` si el efecto está activo y `false` si no lo está. Pero 
esta variable controla el estado desde la interfaz gráfica, la variable `activo` es la cual controla internamente
si el decorador debe mantener funcionando todavia el efecto. El patron decorador permite en este caso agregar
el efecto de la discoteca sin modificar `FondoNormal`, siendo `activar()`y `detener()` los metodos del efecto
Además se implementó `FondoDecorador` ycomo decorador abstracto y `FondoDiscoDecorador` como decorador concreto.

## 3) v3.0.4: Efecto fantasma para los corredores

Se tomó la idea de dibujar copias de los corredores donde cada copia posee una transparencia distinta, estas
mismas son desplazadas hacia atrás generando un efecto "fantasma". La activacion del efecto reside en 
`if(efectoFantasma){ dibujarFantasma(g, c, y)}` que comprueba que este efecto se encuentre activado, por lo tanto
se permite activar o desactivar el  efecto sin necesidad de cambiar el dibujo principal que el corredor posee. 
Además existe un arreglo estático de desplazamiento de copias `int[] desplazamientos` la cual establece la distancia horizontal de cada copia respecto al corredor, por ejemplo 24 pixeles hacia atras, la segunda copia
tendría que estar a menos pixeles, como 15 o 16 y la tercer más cerca al corredor.