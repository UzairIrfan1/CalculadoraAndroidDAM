
package com.example.calculadoraevaluable
// Importacioones
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.calculadoraevaluable.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity(), View.OnClickListener {

    // ATRIBUTOOS

    // Esta variable nos permite acceder a los elementos del XML
    private lateinit var binding: ActivityMainBinding

    // Creamos el objeto que se encargara de construir y resolver las operaciones
    private val operaciones = Operaciones()

    // Esta funcion se ejecuta cuando Android crea la pantalla
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        /* Si savedInstanceState no es null significa que tenemos datos
        guardados de antes, por ejemplo si el usuario giro el movil */
        if (savedInstanceState != null) {

            // Recuperamos la operacion uqe habia escrito el usuario
            // Si no encontramos nada ponemos un 0
            operaciones.operacion =
                savedInstanceState.getString("operacion", "0")

            // Recuperamos tambien el estado en el que estaba la operacion
            // Si no encontramos nada ponemos false
            operaciones.estadoIniciado =
                savedInstanceState.getBoolean("estadoIniciado", false)
        }

        // Aqui vinculamos nuestro XML con el codigo Kotlin
        binding = ActivityMainBinding.inflate(layoutInflater)

        // Y le decimos a Android que utilice esa interfaz
        setContentView(binding.root)

        /* Ahora toca preparar los botones para que cuando el usuario
        pulse alguno se ejecute nuestra funcion onClick */

        // Botones numericos
        binding.cero.setOnClickListener(this)
        binding.uno.setOnClickListener(this)
        binding.dos.setOnClickListener(this)
        binding.tres.setOnClickListener(this)
        binding.cuatro.setOnClickListener(this)
        binding.cinco.setOnClickListener(this)
        binding.seis.setOnClickListener(this)
        binding.siete.setOnClickListener(this)
        binding.ocho.setOnClickListener(this)
        binding.nueve.setOnClickListener(this)

        // Operaciones basicas
        binding.sum.setOnClickListener(this)
        binding.res.setOnClickListener(this)
        binding.por.setOnClickListener(this)
        binding.division.setOnClickListener(this)
        binding.coma.setOnClickListener(this)

        // Botones especiales como resolver, limpiar y borrar
        binding.igual.setOnClickListener(this)
        binding.C.setOnClickListener(this)
        binding.r.setOnClickListener(this)

        /* Estos botones solo existen en horizontal, por eso utilizamos
        el ? para comprobar que no sean null antes de acceder a ellos */
        binding.sen?.setOnClickListener(this)
        binding.cos?.setOnClickListener(this)
        binding.tan?.setOnClickListener(this)
        binding.log?.setOnClickListener(this)
        binding.raiz?.setOnClickListener(this)
        binding.alcuad?.setOnClickListener(this)

        /* Por ultimo mostramos la operacion en pantalla, pero antes
        la mandamos a formatearOperacion para agregar los parentesis visuales */
        binding.salidaUsuario.text = formatearOperacion(operaciones.operacion)
    }

    // Esta funcion se ejecuta cuando el usuario pulsa alguno de los botones
    override fun onClick(v: View?) {

        // Creamos una variable para guardar el caracter del boton pulsado
        var caracter = ""

        /* Con el when comprobamos que boton ha pulsado el usuario
        y dependiendo de su id guardamos un caracter diferente */
        when (v?.id) {

            // Numeros
            R.id.cero -> caracter = "0"
            R.id.uno -> caracter = "1"
            R.id.dos -> caracter = "2"
            R.id.tres -> caracter = "3"
            R.id.cuatro -> caracter = "4"
            R.id.cinco -> caracter = "5"
            R.id.seis -> caracter = "6"
            R.id.siete -> caracter = "7"
            R.id.ocho -> caracter = "8"
            R.id.nueve -> caracter = "9"

            // Operaciones
            R.id.sum -> caracter = "+"
            R.id.res -> caracter = "-"
            R.id.por -> caracter = "x"
            R.id.division -> caracter = "/"
            R.id.coma -> caracter = "."

            // Cientificas
            R.id.sen -> caracter = "sen"
            R.id.cos -> caracter = "cos"
            R.id.tan -> caracter = "tan"
            R.id.log -> caracter = "log₁₀"
            R.id.raiz -> caracter = "√"
            R.id.alcuad -> caracter = "²"

            // Especiales
            R.id.igual -> caracter = "="
            R.id.C -> caracter = "c"
            R.id.r -> caracter = "<"

            // Si por algun motivo no encontramos el boton nos salimos
            else -> return
        }

        /* Ahora mandamos el caracter a nuestro coordinador de operaciones
        que se encargara de construir o resolver la operacion */
        var texto = operaciones.cordinacionOperacion(caracter)

        /* Aqui actualizamos lo que ve el usuario
        Antes pasamos el texto por nuestra funcion de formato
        para que las funciones cientificas se vean con parentesis */
        binding.salidaUsuario.text = formatearOperacion(texto)
    }

    // Esta funcion guarda la operacion cuando Android necesita guardar el estado
    override fun onSaveInstanceState(outState: Bundle) {

        super.onSaveInstanceState(outState)

        /* Guardamos tanto la operacion como el estado iniciado
        porque si giramos el movil no queremos perder lo que estabamos haciendo */
        outState.putString("operacion", operaciones.operacion)
        outState.putBoolean("estadoIniciado", operaciones.estadoIniciado)
    }

    // Funcion encargada de agregar los parentesis de cierre
    private fun cerrarParentesis(resultado: StringBuilder, cantidad: Int) {

        // Creamos un contador para saber cuantos parentesis hemos agregado
        var i = 0

        /* Mientras el contador sea menor que la cantidad recibida
        seguimos agregando parentesis de cierre */
        while (i < cantidad) {

            // Agregamos un parentesis al final del texto
            resultado.append(")")

            // Aumentamos el contador para no repetirlo infinitamente
            i++
        }
    }

    /* Esta funcion es unicamente para lo visual
    Nuestra clase Operaciones trabaja con strings sin parentesis
    asi que aqui modificamos lo que se muestra al usuario
    sin tocar la operacion original */
    private fun formatearOperacion(expresion: String): String {

        // Guardamos las funciones cientificas que queremos detectar
        val funciones = listOf("log₁₀", "sen", "cos", "tan", "√")

        /* StringBuilder nos permite construir un nuevo texto
        agregando los caracteres y los parentesis que necesitamos */
        val resultado = StringBuilder()

        // Posicion por la que vamos recorriendo la expresion
        var indice = 0

        // Cantidad de parentesis que hemos abierto y faltan por cerrar
        var parentesisAbiertos = 0

        // Nos sirve para recordar si lo ultimo que encontramos era una funcion
        var ultimoEraFuncion = false

        // Recorremos la expresion mientras queden caracteres por revisar
        while (indice < expresion.length) {

            /* Buscamos si alguna de las funciones de nuestra lista
            comienza justo en la posicion que estamos revisando
            firstOrNull devuelve la primera encontrada o null si no hay ninguna */
            val funcion = funciones.firstOrNull {
                expresion.startsWith(it, indice)
            }

            // Si hemos encontrado una funcion cientifica entramos aqui
            if (funcion != null) {

                // Agregamos el nombre de la funcion y abrimos un parentesis
                resultado.append(funcion).append("(")

                // Como hemos abierto otro parentesis aumentamos el contador
                parentesisAbiertos++

                /* Avanzamos tantas posiciones como caracteres tenga la funcion
                Por ejemplo sen ocupa 3 posiciones */
                indice += funcion.length

                // Guardamos que lo ultimo encontrado ha sido una funcion
                ultimoEraFuncion = true

                // Saltamos al siguiente recorrido del while
                continue
            }

            // Si no encontramos una funcion cogemos el caracter actual
            val caracter = expresion[indice]

            // Comprobamos si el caracter es un operador aritmetico
            val esOperador = caracter in "+-x/"

            /* Aqui tenemos otra vez el problema de la E que nos dio guerra
            Si encontramos un + o un - y justo antes hay una E
            significa que ese signo forma parte del exponente del numero
            y no lo tenemos que tratar como una suma o resta */
            val esSignoExponente =
                caracter in "+-" &&
                        indice > 0 &&
                        expresion[indice - 1] == 'E'

            /* Ahora comprobamos si el + o el - puede ser un signo unario
            Es decir un signo que acompaña a un numero
            como el -7 en vez de una resta entre dos numeros

            Para eso miramos si esta al principio de la expresion
            si antes habia otro operador o si acabamos de encontrar una funcion */
            val esSignoUnario =
                caracter in "+-" &&
                        (indice == 0 ||
                                expresion[indice - 1] in "+-x/" ||
                                ultimoEraFuncion)

            /* Si encontramos un operador aritmetico de verdad
            que no pertenece a un exponente ni es un signo unario
            cerramos los parentesis que tengamos abiertos */
            if (esOperador && !esSignoExponente && !esSignoUnario) {

                // Llamamos a nuestra otra funcion para cerrarlos
                cerrarParentesis(resultado, parentesisAbiertos)

                // Como ya los hemos cerrado reiniciamos el contador
                parentesisAbiertos = 0
            }

            /* Si encontramos un elevado al cuadrado tambien cerramos
            los parentesis que hubiera abiertos antes de agregar el ² */
            if (caracter == '²') {

                cerrarParentesis(resultado, parentesisAbiertos)

                // Ya no quedan parentesis pendientes
                parentesisAbiertos = 0
            }

            // Agregamos el caracter que estabamos revisando al nuevo texto
            resultado.append(caracter)

            /* Como en este recorrido no encontramos una funcion nueva
            dejamos esta variable en false */
            ultimoEraFuncion = false

            // Avanzamos una posicion para seguir con el siguiente caracter
            indice++
        }

        /* Cuando terminamos de recorrer toda la expresion
        puede que hayan quedado parentesis sin cerrar
        asi que cerramos todos los que falten */
        cerrarParentesis(resultado, parentesisAbiertos)

        // Convertimos el StringBuilder en un String y lo devolvemos
        return resultado.toString()
    }
}
