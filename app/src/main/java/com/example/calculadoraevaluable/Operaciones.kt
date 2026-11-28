package com.example.calculadoraevaluable

// Importaciooones
import kotlin.math.cos
import kotlin.math.sqrt
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tan
import kotlin.math.log10

class Operaciones {
    // ATRIBUTOOS
    var operacion: String = "0"
    var estadoIniciado: Boolean = false
    // Funciones
    fun cordinacionOperacion(caracter: String ): String{
        if(!"=".equals(caracter)){
            var realizado: Boolean = construccion(caracter)
            if(!realizado){
                operacion = "0"
                return "Hubo un error"
            }
            return operacion
        }else{
            try {
                // Si termina en . mejor evitar que haga algo rarito
                if (operacion.endsWith(".")) {
                    return operacion
                }
                resolucion()
            } catch (e: NumberFormatException) {
                // Si algun numero no se puede convertir a Double
                operacion = "0"
                estadoIniciado = false
                return "Error"
            } catch (e: IndexOutOfBoundsException) {
                // Si intentamos acceder a una posicion que no existe
                operacion = "0"
                estadoIniciado = false
                return "Error"
            }
        }
        return operacion
    }
    //Funcion que construye en el programa las operaciones en formato String
    private fun construccion(caracter: String): Boolean{
        // Proteccion para listillos que se les ocurra añadir un infinito haciendo 1/0 y luego añadir
        //cualquier numero
        if (operacion == "Infinity" ||
            operacion == "-Infinity" ||
            operacion == "NaN") {

            operacion = "0"
            estadoIniciado = false
        }
        // Si el usuario pulsa el boton C sobrescribimos el valor con un 0
        if("c".equals(caracter)){
            estadoIniciado = false
            operacion = "0"
            return true
        }
        // Si el usuario presiona el boton de retroceso hace esto
        if ("<".equals(caracter)){
            // En caso de que la operacion este en su estado inicial osea un 0
            if("0".equals(operacion)){
                // No hacemos ninguna modificacion
                estadoIniciado = false
                return true
            }
            // Por defecto borramos un caracter
            var cantidad = 1

            // Si termina en logaritmo borramos sus 5 caracteres de golpe
            if (operacion.endsWith("log₁₀")) {
                cantidad = 5
            }

            // Si termina en una funcion trigonometrica borramos sus 3 caracteres
            else if (operacion.endsWith("sen") ||
                operacion.endsWith("cos") ||
                operacion.endsWith("tan")) {
                cantidad = 3
            }

            // Borramos la cantidad de caracteres que corresponda
            operacion = operacion.dropLast(cantidad)

            // Si nos quedamos sin nada volvemos al estado inicial
            if (operacion.isEmpty() || operacion == "0") {
                operacion = "0"
                estadoIniciado = false
            }

            return true
        }
        // Si el ultimo numero termina en punto no permitimos operadores
        if (operacion.endsWith(".") &&
            (caracter == "+" || caracter == "-" ||
                    caracter == "x" || caracter == "/" ||
                    caracter == "sen" || caracter == "cos" ||
                    caracter == "tan" || caracter == "log₁₀" ||
                    caracter == "√" || caracter == "²")) {

            return true
        }
       //Comprobacion si hay otro punto
        if(".".equals(caracter)){
            if (operacion.contains(".")) {
                // Recorremos desde el final para comprobar si el ultimo numero ya tiene un punto
                var indice = operacion.length - 1
                while (indice >= 0) {
                    // Si encontramos un punto significa que este numero ya tiene uno
                    if (operacion[indice] == '.') {
                        return true
                    }
                    // Si encontramos un operador dejamos de buscar
                    if (!operacion[indice].isDigit()) {
                        // Si es el signo de un exponente no lo tratamos como operador
                        if ((operacion[indice] == '+' || operacion[indice] == '-') &&
                            indice > 0 && operacion[indice - 1] == 'E') {
                            indice -= 2
                            continue
                        }
                        // La E tambien forma parte del numero
                        if (operacion[indice] == 'E') {
                            indice--
                            continue
                        }
                        break
                    }
                    indice--
                }
            }

            // Si termina en un operador no permitimos poner el punto
            if (
                operacion.endsWith("+") ||
                operacion.endsWith("-") ||
                operacion.endsWith("x") ||
                operacion.endsWith("/") ||
                operacion.endsWith("sen") ||
                operacion.endsWith("cos") ||
                operacion.endsWith("tan") ||
                operacion.endsWith("log₁₀") ||
                operacion.endsWith("√") ||
                operacion.endsWith("²")
            ) {
                return true
            }
            // Si estamos en el estado inicial agregamos el punto al cero
            if("0".equals(operacion)){
                operacion += caracter
                estadoIniciado = true
                return true
            }

        }
        // Si la operacion esta en su estado inciial
        if("0".equals(operacion)){

            // Si el estado iniciado es true
            if (estadoIniciado){
                // Y si lo que ha pulsado el usuario es alguna oepracion cientifica
                if ("cos".equals(caracter)||"sen".equals(caracter)||"tan".equals(caracter)||
                    "log₁₀".equals(caracter)||"√".equals(caracter) ||"+".equals(caracter) ||
                    "-".equals(caracter) || "x".equals(caracter)
                    || "/".equals(caracter) ||"²".equals(caracter)){
                    // Si es una funcion cientifica que va antes del numero
                    if ("cos".equals(caracter)||"sen".equals(caracter)||"tan".equals(caracter)||
                        "log₁₀".equals(caracter)||"√".equals(caracter)){

                        estadoIniciado = true
                        // Añadimos una x al final para indicar que hay una multiplicacion
                        operacion +="x"
                        /* Lo mismo pero ahora ponemos el caracter que ha llegado osea cualquier
                        operador prefijo*/
                        operacion +=caracter
                        return true
                    }

                    estadoIniciado = true
                    // Si no era una funcion prefija agregamos el operador directamente
                    operacion += caracter
                    return true
                }
                estadoIniciado = true
                // De lo contrario sera un numero asi que sobreescribimos su valor
                operacion = caracter

            /* Si el estado no esta iniciado */
            }else{
                /* y si el operador que ha pulsado el usuario es alguno de aritmetica basica
                * o tambien si es elevado al cuadrado aplica lo mismo*/
                if("+".equals(caracter) || "-".equals(caracter)
                    || "x".equals(caracter) || "/".equals(caracter) ||"²".equals(caracter) ){
                    // Iniciamos el estado
                    estadoIniciado = true
                    // y aumentamos una posicion y agregamos ese caracter a esa posicion
                    operacion += caracter
                    return  true
                }
                // De loc ontrario sera un operador cientifico y directamente ya sobrescribo el
                // Si es una funcion cientifica sobrescribimos el 0 con el operador
                estadoIniciado = true
                operacion = caracter
            }
            return true
        }
        /* Si la operacion no esta en su estado inicial de 0 llega aqui y miramos si es un operador
        Lo uqe el usuario ha pulsado*/
        if("+".equals(caracter) ||"-".equals(caracter) || "x".equals(caracter)
            || "/".equals(caracter) || "√".equals(caracter) || "²".equals(caracter)
            || "sen".equals(caracter) || "cos".equals(caracter) || "tan".equals(caracter)
            || "log₁₀".equals(caracter) ){
            // Hay otro operador antes?
            if (
                operacion.endsWith("+") ||
                operacion.endsWith("-") ||
                operacion.endsWith("x") ||
                operacion.endsWith("/") ||
                operacion.endsWith("sen") ||
                operacion.endsWith("cos") ||
                operacion.endsWith("tan") ||
                operacion.endsWith("log₁₀") ||
                operacion.endsWith("√") ||
                operacion.endsWith("²")
            ){

                // El parametro llegado es un -?
                if("-".equals(caracter)){
                    /* Aqui prefiero directamente decirle tu no pasas si la ultima posicion
                    contiene un logaritmo o una raiz*/
                    if(operacion.endsWith("log₁₀") ||
                        operacion.endsWith("√")){
                        estadoIniciado = true
                        return true
                    }
                    // Con los siguientes da igual aumenta una posicion y agregamos el negativo
                    if ( operacion.endsWith("x") ||
                        operacion.endsWith("/") ||
                        operacion.endsWith("sen") ||
                        operacion.endsWith("cos") ||
                        operacion.endsWith("tan") ||
                        operacion.endsWith("²")){
                        operacion+=caracter
                        estadoIniciado = true
                        return true
                    }
                    // Y por descarte nos quedan 2 suma y resta ahi ya quitamos esa posicion y agregamos el nuevo

                    operacion = operacion.dropLast(1)
                    operacion += caracter
                    estadoIniciado = true
                    return true
                }

               // El parametro es otro signo aritmetico basico?
                if("+".equals(caracter)
                    || "x".equals(caracter)
                    || "/".equals(caracter) ){
                    //El ultimo caracter de la operacion es uno cientifico?
                    if( operacion.endsWith("sen") ||
                        operacion.endsWith("cos") ||
                        operacion.endsWith("tan") ||
                        operacion.endsWith("log₁₀") ||
                        operacion.endsWith("√") ){
                        estadoIniciado =true
                        // No modificar nada
                        return true
                    }
                    // El utlimo es otro aritmetico quitando el negativo?
                    if(operacion.endsWith("+") ||
                        operacion.endsWith("x") ||
                        operacion.endsWith("/") ){
                        // Modificarlo por el caracter nuevo
                        operacion = operacion.dropLast(1)
                        operacion += caracter
                        estadoIniciado =true
                        return true
                    }
                    // Si el ultimo caracter es un negativo
                    if (operacion.endsWith("-")) {
                        val medida = operacion.length
                        if (operacion.length >= 2) {
                            // Comprobar el carácter anterior para no crear una operacion invalida
                            if (operacion[medida-2].equals('/')
                                || operacion[medida-2].equals('x')
                                || operacion[medida-2].equals('n')
                                || operacion[medida-2].equals('s') ) {
                                estadoIniciado = true
                                return true
                            }
                        }
                        // De lo contrario modificarlo por el caracter nuevo
                        operacion = operacion.dropLast(1)
                        operacion += caracter
                        estadoIniciado =true
                        return true
                    }
                    // Si o si sera un al cuadrado el anterior
                    operacion += caracter
                    estadoIniciado =true
                    return true
                }
                // El anterior era un cuadrado?
                if(operacion.endsWith("²")) {
                    // Si el usuario ha mandado operador cientifico prefijo
                    if ("√".equals(caracter) || "sen".equals(caracter)
                        || "cos".equals(caracter) || "tan".equals(caracter)
                        || "log₁₀".equals(caracter)
                    ) {
                        // Añadimos el signo de multiplciaccion y el caracter mandado por el usuario
                        operacion += "x"
                        estadoIniciado = true
                        operacion += caracter
                        // Esta parte es para controlar mas lo visual que sea legible <
                        return true
                    } else {
                        // De lo contrario agregamos directamente el caracter y ya
                        estadoIniciado = true
                        operacion += caracter
                        return true
                    }
                }

                //El parametro es un signo cientifico prefijo?
                if("√".equals(caracter) || "sen".equals(caracter)
                    || "cos".equals(caracter) || "tan".equals(caracter)
                    || "log₁₀".equals(caracter)){
                    estadoIniciado = true
                    // Agregamos el parametro de una
                    operacion += caracter
                    return true

                }
                // Era una elevacion al cuadrado? No modificamos nada
                if("²".equals(caracter)){
                    estadoIniciado = true
                    return true
                }
            }
            // En caso de que directamente no terminase con alguno de esos la cadena string
            // Si lo que llega es algun operador prefijo cientifico
            if ("sen".equals(caracter) || "cos".equals(caracter)
                || "tan".equals(caracter) || "log₁₀".equals(caracter)
                || "√".equals(caracter)){
                // añadimos una X de multiplicacion
                operacion+="x"

                estadoIniciado = true
                // Añadimos el caracter cientifico
                operacion+=caracter
                return true

            }
            // De lo contrario agregamos el operador de una y ya
            estadoIniciado = true
            operacion+=caracter
            return true
            }

        if (operacion.endsWith("²")) {
            return true
        }
        // Si lo que mando el usuario es un 0
        if("0".equals(caracter)){
            // Y la operacion no este en su estado inicial de 0
            if(!"0".equals(operacion)){
                // Agregamos el cero a la operacion
                operacion+=caracter
                estadoIniciado = true
                return true
            }
            // De lo contrario iniciamos el estado y ya no se necesita modificar el valor
            estadoIniciado = true
            return true
        }

        /* Si no ha entrado en ninguna condicion anterior agregamos el caracter porque lo unico
        que llegaria tan lejos es un . o un numero*/
        operacion += caracter
        estadoIniciado = true
        return true


    }
    private fun resolucion(){
        // Variable para ver si solo contiene numeros el string
        var esNumero = operacion.toDoubleOrNull() != null
        // Mientras no sea unicamente numeros se entra al bucle
        while (!esNumero){
            // Guardamos la operacion antes de intentar resolverla
            val operacionAnterior = operacion
            //Si contiene algun operador entra al if
            if (operacion.contains("x") || operacion.contains("/")
                || operacion.contains("+") || operacion.contains("-")
                ||operacion.contains("cos") || operacion.contains("tan")
                || operacion.contains("sen") || operacion.contains("log₁₀")
                || operacion.contains("√") || operacion.contains("²")){
                /* COMPROBACION SI LA OPERACION ESTA INCOMPLETA*/
                // Variable para encontrar el primer operador
                var indice = operacion.findAnyOf(listOf("√","sen","tan","cos","log₁₀","²","x","+","-","/"))
                // Valor de la posicion del operador
                val primerIndice: Int = indice?.first ?: -1
                // Valor operador
                val operador = indice?.second // aqui consigo directamente el valor de operador
                // Almacenamos el valor del ultimo caracter de la operacion
                val tamanio = operacion.length -1
                // Vemos si  primer indice es menor que la ultima posicion de operacion
                val hayAlgo = primerIndice < tamanio
                // Valor del ultimo caracter
                val ultimoCar = operacion[tamanio]
                // Si no hay nada mas hacemos un return

                // Comprobamos que el ultimo caracter no sea una operacion de lo contrario lo cortamos
                // por ser una operacion incompleta a menos de que sea un al cuadrado ahi si estaria bien
                if (ultimoCar == 'n' || ultimoCar == '₀' || ultimoCar == '√' || ultimoCar == 's'
                        || ultimoCar == 'x' || ultimoCar == '/' || ultimoCar == '-' || ultimoCar == '+') {
                    return
                }

                // Si operacionc ontiene algun caracter cientifico
                if(operacion.contains("cos") ||
                    operacion.contains("tan") ||
                    operacion.contains("sen") ||
                    operacion.contains("log₁₀") ||
                    operacion.contains("√") ||
                    operacion.contains("²")){
                    // Localizamos la posicion del primer operador de estos
                    val primerOperador = operacion.findAnyOf(
                        listOf("√","sen","tan","cos","log₁₀","²"))
                    // Almacenamos su posicion en un int y si nos llegase un nulo se vuelve un -1
                    // uSANDO el operador Elvis
                    var primerCaracterOp: Int = primerOperador?.first ?: -1
                    // Guardamos el valor string que puede ser null
                    var signo = primerOperador?.second
                    // Guardamos cuantos caracteres tiene el operador y si es null ponemos 0
                    var salto = signo?.length ?: 0
                    // Creo 2 variables que mas adelante usare
                    var resultado: Double = 0.0
                    var stringResult: String = ""
                    // Si el signo es una es elevado al cuadrado
                    if("²".equals(signo)){

                        // A buscar si hay antes un operador
                        var antePrimerOperador = operacion.findLastAnyOf(listOf(
                            "√","sen","tan","cos","log₁₀","x","/","+","-"),
                            startIndex = primerCaracterOp-salto)
                        // Variable que almacenara el primer operador
                        var primerNumero: String
                        // Variable que guarda
                        var anteCaracterOp: Int = antePrimerOperador?.first ?: -1

                        var anteSigno = antePrimerOperador?.second
                        /* Esta es otra comprobacion importante porque a la hora de probar el programa
                        vi que se cerraba el programa porque se me olvido que E es un numero en las mates
                        Entonces comprobamos antes que antecaracter exista osea el operador
                        encontrado a la izquierda realmente exista*/
                        if(anteCaracterOp != 0 && anteCaracterOp != -1){
                            /* Y esta comprobacion tambien es importante porque el numero E
                            * a la hora de tener un + o un - pasa a ser parte del numero es
                            * decir si encontramos un + y - tendremos que revisar que realmente
                            * sea un operador de resta o suma no parte de el numero E porque si no
                            * no mandaria el numero completo y eso me haria boom al programa*/
                            if("+".equals(anteSigno) || "-".equals(anteSigno)){
                                /* Entonces si entra ahora toca mirar que en la siguiente posicion
                                 no este ese E molesto en caso de que este actualizamos la E
                                 por ejemplo 20x1.0E-7² vale aqui por ejemplo ante caracter
                                  lo detectaria en el - ahi nuestro programa en vez de tratarlo
                                  como un numero lo trataria como una resta y reventaria entonces
                                  hay que asegurarse de que en la posicion anterior a esa no haya
                                  una E porque si no pasa a formar parte de ese numero y habria
                                  que tratarlo como lo que es un numero por esto esta deteccion de
                                  la E */
                                if (operacion[anteCaracterOp-1] == 'E'){
                                    var temp =  operacion.findLastAnyOf(listOf(
                                        "√","sen","tan","cos","log₁₀","x","/","+","-"),
                                        startIndex = anteCaracterOp-salto)
                                    //aqui ya sobreescribimos el valor con lo encontrado
                                    anteCaracterOp = temp?.first ?: -1
                                    anteSigno = temp?.second
                                }
                            }
                        }

                        // Si antePrimerOperador devuelve un -1 posicion es que no habia operador entonces
                        if(anteCaracterOp == -1){
                            anteCaracterOp = 0 }
                        //Buscamos el valor del primer numero desde la primera posicion hasta la posicion
                        // que va antes del primer operador
                        primerNumero = operacion.substring(anteCaracterOp, primerCaracterOp)
                        // Si el valor del primer caracter es un - es un numero negativo o una resta
                        if (operacion[anteCaracterOp] == '-') {
                            primerNumero = operacion.substring(anteCaracterOp+1, primerCaracterOp)
                            anteCaracterOp += 1

                        } else if (anteCaracterOp != 0) {
                            primerNumero = operacion.substring(anteCaracterOp+1, primerCaracterOp)
                            anteCaracterOp += 1
                        }
                        // Asignamos a un val el valor de nuestro trozo string convertido en double
                        val numPrim = primerNumero.toDouble()
                        resultado = cuadrado(numPrim)
                        stringResult = resultado.toString()

                        operacion = operacion.replaceRange(anteCaracterOp,
                            primerCaracterOp+salto, stringResult)

                    }
                    else{
                        if("cos".equals(signo) || "sen".equals(signo) ||"tan".equals(signo) ){
                            salto = 3
                        }
                        if ("log₁₀".equals(signo)){
                            salto = 5
                        }
                        if("√".equals(signo)){
                            salto = 1
                        }
                        // Esta es una parte importante del programa normalmente las funciones cientificas
                        // Se pueden anidar es decir agregar una detras de otra obviamente con parentesis
                        //Este es el bucle que se encarga de resolver e interpretar esa parte
                        /*Primero vaidamos que la posicion de nuestro caracter mas la de su salto no
                          sea mayor que el tamaño de la operacion construida si no podria darnos
                          errores de acceso a posiciones invalidas
                        */
                        if (primerCaracterOp+salto < operacion.length) {
                            //Mientras no sea mas grande que operacion construida se repetira
                            while (primerCaracterOp + salto < operacion.length) {
                                /* Aqui almacenamos la siguiente poscion mediante
                                el numero de posiciones de salto mas la posicion en la que esta el
                                primer caracter cientifico detectado para ver si mas adelante
                                no hay otro caracter cientifico
                                 */
                                val siguientePos = primerCaracterOp + salto
                                val operadorTemp = operacion.findAnyOf(
                                    listOf("√", "sen", "cos", "tan", "log₁₀"),
                                    startIndex = siguientePos
                                )
                                // En caso de que no encuentre nada se pira de una y ya esta
                                if (operadorTemp == null) {
                                    break
                                }
                                // Y en el caso que tampoco este en la siguiente posicion el operador
                                // nos salimos del bucle
                                if (operadorTemp.first != siguientePos) {
                                    break
                                }

                                /* Y si hasta ahora no salto ni uno es que habia un operador entonces
                                  sobreescribimos las vairables con los nuevos valores para repetir
                                  el proceso enel bucle
                                */
                                primerCaracterOp = operadorTemp.first
                                signo = operadorTemp.second
                                salto = operadorTemp.second.length
                            }
                        }


                        //Localizar un segundo operador a partir de la siguiente posicion de nuestro operador
                        val segundoOperador = operacion.findAnyOf(listOf(
                            "²","x","/","+","-"),
                            startIndex = primerCaracterOp+salto)

                        var segundoCaracterOp: Int = segundoOperador?.first ?: -1

                        var segundoSigno = segundoOperador?.second
                        // En caso de que fuera un negativo el siguiente

                        if(segundoCaracterOp == primerCaracterOp+salto){
                            // Buscamos el siguiente operador  a partir del siguiente al -
                            val temp = operacion.findAnyOf(listOf("²","x","/","+","-"),
                                startIndex = segundoCaracterOp+1)
                            segundoCaracterOp = temp?.first ?: -1
                            segundoSigno = temp?.second
                        }
                        if( segundoCaracterOp != -1 && segundoCaracterOp != operacion.length-1){
                            if("+".equals(segundoSigno) || "-".equals(segundoSigno)){
                                if (operacion[segundoCaracterOp-1] == 'E'){
                                    val temp = operacion.findAnyOf(listOf("²","x","/","+","-"),
                                        startIndex = segundoCaracterOp+1)
                                    segundoCaracterOp = temp?.first ?: -1
                                    segundoSigno = temp?.second
                                }
                            }
                        }

                        var segunNum: String
                        // En el caso de que no habia un segundo operador
                        if(segundoCaracterOp == -1){
                            segundoCaracterOp = operacion.length
                        }

                        segunNum =operacion.substring(primerCaracterOp+salto,segundoCaracterOp)
                        val numSegun =  segunNum.toDouble()
                        // Un swiitch para aplicarle la operacion dependiendo del signo cientifico
                        when (signo) {
                            "√" ->{ resultado = raizCuadrad(numSegun) }
                            "sen" -> { resultado = seno(numSegun) }
                            "cos" -> { resultado = cose(numSegun) }
                            "tan" -> resultado = tang(numSegun)
                            "log₁₀" -> resultado = loga(numSegun)
                            else -> println("Operador desconocido")
                        }
                        // Una vez tengamos el resultado de la operacion ya solo queda converirlo
                        // en un strrring
                        stringResult = resultado.toString()
                        // Y aqui como guardamos la posicion del rango del numero lo sustituimos por
                        // el resultado y ya esta asi de simple ya tenemos la operacion reuslta
                        operacion = operacion.replaceRange(primerCaracterOp,
                            segundoCaracterOp, stringResult)
                    }




                }
                else{

                    if(operacion.contains("x") || operacion.contains("/")){

                        // Localizamos la posicion del primera operacion de division y multiplicacion
                        val primerOperador = operacion.indexOfAny(charArrayOf('x', '/'))
                        //  Almacenamos su valor para usarlo mas tarde
                        val primerCaracterOp = operacion[primerOperador]
                        // Tratamos de localizar el segundo operador
                        var segundoOperador = operacion.indexOfAny(charArrayOf('x','-','+','/'),
                            //empezando a partir del siguiente de nuestro primer operador
                            startIndex = primerOperador+1)



                        // Si segundo operador tiene literalmente la siguiente posicion es un -
                        if(segundoOperador == primerOperador+1){
                            // Buscamos el siguiente operador  a partir del siguiente al -
                            segundoOperador = operacion.indexOfAny(charArrayOf('x','-','+','/'),
                                startIndex = segundoOperador+1)
                        }

                        if (segundoOperador != -1 && segundoOperador != operacion.length-1){
                            if(operacion[segundoOperador] == '+' ||operacion[segundoOperador] == '-'){
                                if (operacion[segundoOperador-1] == 'E'){
                                    segundoOperador = operacion.indexOfAny(charArrayOf('x','-','+','/'),
                                        startIndex = segundoOperador+1)
                                }
                            }
                        }


                        var segunNum: String
                        // Si la posicion devuelta es un -1 es por que no habia mas operadores
                        if(segundoOperador == -1){
                            // Segundo operador pasa a tener el tamaño de la totalidad de posicion quehay
                            segundoOperador = operacion.length
                            /* Conseguimos el valor del segundo numero añadiendo un +1 al final por que
                            Kotlin excluye el ultimo numero de substrin */
                            segunNum = operacion.substring(primerOperador+1, segundoOperador)

                        }else {
                            // En caso de que si encontrase un operador
                            segunNum = operacion.substring(primerOperador+1, segundoOperador)
                        }

                        // Buscamos el siguiente operador empezando por la siguiente posicion
                        var antePrimerOperador = operacion.lastIndexOfAny(charArrayOf('x','-','+','/'),
                            startIndex = primerOperador-1)
                        // Variable que almacenara el primer numero
                        var primerNumero: String
                        // Si antePrimerOperador devuelve un -1 posicion es que no habia operador entonces
                        if(antePrimerOperador == -1){
                            antePrimerOperador = 0 }

                        if(antePrimerOperador != 0 && antePrimerOperador != -1){
                            if(operacion[antePrimerOperador] == '+' ||operacion[antePrimerOperador] == '-'){
                                if (operacion[antePrimerOperador-1] == 'E'){
                                    antePrimerOperador = operacion.lastIndexOfAny(charArrayOf('x','-','+','/'),
                                        startIndex = antePrimerOperador-1)
                                }
                            }
                        }

                        //Buscamos el valor del primer numero desde la primera posicion hasta la posicion
                        // que va antes del primer operador
                        primerNumero = operacion.substring(antePrimerOperador, primerOperador)
                        // Si el valor del primer caracter es un - es un numero negativo o una resta
                        if(operacion[antePrimerOperador] == '-'){
                            // Guardamos el valor incluyendo el -
                            primerNumero = operacion.substring(antePrimerOperador, primerOperador)

                        }


                        if (antePrimerOperador!=0){
                            // De lo contrario sera otro operador y guardamos unciamente el valor del num
                            primerNumero = operacion.substring(antePrimerOperador+1, primerOperador)
                            antePrimerOperador = antePrimerOperador+1
                        }
                        // Asignamos a un val el valor de nuestro trozo string convertido en double
                        val numPrim = primerNumero.toDouble()
                        val numSegun =  segunNum.toDouble()
                        // Declaramos la variable resultado
                        var resultado: Double = 0.0
                        // Si nuestro primer caracter detectado es una x llamamos a la multiplciacion si no
                        // llama a la division
                        if(primerCaracterOp == 'x'){
                            resultado = multiplicacion(numPrim,numSegun)
                        }else{
                            resultado = division(numPrim,numSegun)
                        }
                        // Convertimos el double en string
                        val stringResult = resultado.toString()
                        operacion = operacion.replaceRange(antePrimerOperador,segundoOperador, stringResult)

                    } else{
                        // Si la operacion contiene un + o un -

                        if(operacion.contains("+") || operacion.contains("-")){

                            // Localizamos la posicion del primera operacion de suma y resta
                            var primerOperador = operacion.indexOfAny(charArrayOf('+', '-'), startIndex = 1)
                            /* Este bucle sirve para comprobar el problema de la E tambien
                            Mientras primer operador sea mayor a 0 y que primer operador tenga
                            en la posicion anterior una E entra al bucle y busca una suma o resta
                            real
                             */
                            while (primerOperador > 0 &&  operacion[primerOperador - 1] == 'E') {

                                primerOperador = operacion.indexOfAny(
                                    charArrayOf('+', '-'),
                                    startIndex = primerOperador + 1
                                )
                            }
                            // Si devuelve -1 es que no hemos encontrado ninguna suma o resta que resolver
                            if(primerOperador != -1){
                                //  Almacenamos su valor para usarlo mas tarde
                                val primerCaracterOp = operacion[primerOperador]
                                // Tratamos de localizar el segundo operador
                                var segundoOperador = operacion.indexOfAny(charArrayOf('-','+'),
                                    //empezando a partir del siguiente de nuestro primer operador
                                    startIndex = primerOperador+1)
                                // Si segundo operador tiene literalmente la siguiente posicion es un -
                                if(segundoOperador == primerOperador+1){
                                    // Buscamos el siguiente operador  a partir del siguiente al -
                                    segundoOperador = operacion.indexOfAny(charArrayOf('-','+'),
                                        startIndex = segundoOperador+1)

                                }
                                if (segundoOperador != -1 && segundoOperador != operacion.length-1){
                                    if(operacion[segundoOperador] == '+' ||operacion[segundoOperador] == '-'){
                                        if (operacion[segundoOperador-1] == 'E'){
                                            segundoOperador = operacion.indexOfAny(charArrayOf('-','+'),
                                                startIndex = segundoOperador+1)
                                        }
                                    }
                                }
                                var segunNum: String

                                    // Buscamos el siguiente operador  a partir del siguiente al -



                                // Si la posicion devuelta es un -1 es por que no habia mas operadores
                                if(segundoOperador == -1){
                                    // Segundo operador pasa a tener el tamaño de la totalidad de posicion quehay
                                    segundoOperador = operacion.length
                                    /* Conseguimos el valor del segundo numero añadiendo un +1 al final por que
                                    Kotlin excluye la ultima posicion de substring */
                                    segunNum = operacion.substring(primerOperador+1, segundoOperador)

                                }else {
                                    // En caso de que si encontrase un operador
                                    segunNum = operacion.substring(primerOperador+1, segundoOperador)
                                }
                                // Buscamos el siguiente operador empezando por la siguiente posicion
                                var antePrimerOperador = operacion.lastIndexOfAny(charArrayOf('-','+'),
                                    startIndex = primerOperador-1)
                                // Variable que almacenara el primer numero
                                var primerNumero: String
                               if(antePrimerOperador != 0 && antePrimerOperador != -1){
                                   if(operacion[antePrimerOperador] == '+' ||operacion[antePrimerOperador] == '-'){
                                       if (operacion[antePrimerOperador-1] == 'E'){
                                           antePrimerOperador = operacion.lastIndexOfAny(charArrayOf('-','+'),
                                               startIndex = antePrimerOperador-1)
                                       }
                                   }
                               }

                                // Si antePrimerOperador devuelve un -1 posicion es que no habia operador entonces
                                if(antePrimerOperador == -1){
                                    antePrimerOperador = 0
                                    primerNumero = operacion.substring(antePrimerOperador, primerOperador)
                                }
                                //Buscamos el valor del primer numero desde la primera posicion hasta la posicion
                                // que va antes del primer operador
                                primerNumero = operacion.substring(antePrimerOperador, primerOperador)
                                // Si el valor del primer caracter es un - es un numero negativo o resta anterior
                                if(operacion[antePrimerOperador] == '-'){
                                    // Guardamos el valor incluyendo el -
                                    primerNumero = operacion.substring(antePrimerOperador, primerOperador)
                                }
                                if (antePrimerOperador != 0){
                                    // De lo contrario sera otro operador y guardamos unciamente el valor del num
                                    primerNumero = operacion.substring(antePrimerOperador+1, primerOperador)
                                    antePrimerOperador = antePrimerOperador+1
                                }
                                // Asignamos a un val el valor de nuestro trozo string convertido en double
                                val numPrim = primerNumero.toDouble()
                                val numSegun =  segunNum.toDouble()
                                // Declaramos la variable resultado
                                var resultado: Double = 0.0
                                // Si nuestro primer caracter detectado es un + llamamos a la suma si no
                                // llama a la resta
                                if(primerCaracterOp == '+'){
                                    resultado = suma(numPrim,numSegun)
                                }else{
                                    resultado = resta(numPrim,numSegun)
                                }
                                // Convertimos el double en string
                                val stringResult = resultado.toString()
                                operacion = operacion.replaceRange(antePrimerOperador,segundoOperador, stringResult)

                            }
                        }


                    }
                }





            }

            // Si la operacion no ha cambiado significa que no hemos podido resolver
            if (operacion == operacionAnterior) {
                operacion = "0"
                estadoIniciado = false
                return
            }
            // Y por ultimo volvemos a comprobar si ya solo queda un numero
            // Si es asi el while terminara
            esNumero = operacion.toDoubleOrNull() != null
        }

    }

    // Funciones para resolver
    private fun multiplicacion(primerNum: Double, segundoNum: Double): Double{
        return primerNum*segundoNum
    }
    private fun suma(primerNum: Double, segundoNum: Double): Double {
        return primerNum+segundoNum }
    private fun division(primerNum: Double, segundoNum: Double): Double{
        return primerNum/segundoNum
    }
    private fun resta(primerNum: Double, segundoNum: Double): Double{
        return primerNum-segundoNum

    }
    private fun raizCuadrad(num: Double): Double {
        return sqrt(num)
    }
    private fun cuadrado(primerNum: Double): Double {
        return primerNum.pow(2.0)
    }
    private fun cose(primerNum: Double): Double {
        return cos(Math.toRadians(primerNum))
    }

    private fun tang(primerNum: Double): Double {
        return tan(Math.toRadians(primerNum))
    }

    private  fun seno(primerNum: Double): Double {
        return sin(Math.toRadians(primerNum))
    }

    private fun loga(primerNum: Double): Double {
        return log10(primerNum)
    }


}