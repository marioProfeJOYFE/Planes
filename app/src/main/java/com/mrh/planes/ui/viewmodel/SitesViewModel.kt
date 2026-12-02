package com.mrh.planes.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mrh.planes.data.listaSitios
import com.mrh.planes.ui.state.SitesUiState
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SitesViewModel : ViewModel() {

    //SOLO SE PUEDE TOCAR DESDE el VIEWMODEL,
    // y es el que sufrirá las modificaciones
    private val _uiState = MutableStateFlow(
        SitesUiState(sitios = listaSitios)
    )

    // SOLO SE ENCARGA DE MOSTRAR EL ESTADO ACTUAL de _uiState en la INTERFAZ
    // que consuma este ViewModel
    val uiState = _uiState.asStateFlow()

    //Bloque de codigo que se ejecuta en cuanto se crea este ViewModel
    init {
        probarBloqueo()
    }

    fun cambiarFavorito(sitioId: Int) {
        _uiState.update { estadoActual ->
            estadoActual.copy(
                sitios = estadoActual.sitios.map { sitio ->
                    if (sitio.id == sitioId) {
                        sitio.copy(
                            esFavorito = !sitio.esFavorito
                        )
                    } else {
                        sitio
                    }
                }
            )
        }
    }

    fun cambiarBusqueda(texto: String) {
        _uiState.update { estadoActual ->
            estadoActual.copy(
                textoBusqueda = texto
            )
        }
    }

    fun probarBloqueo() {
        //Lanzar una corrutina desde el alcance del viewmodel
        //con el disparador en el hilo de Entrada/Salida (Dispatchers.IO)
        viewModelScope.launch(Dispatchers.IO) {
            //Actualizamos isLoading a true para simular una carga de datos
            _uiState.update { estadoActual ->
                estadoActual.copy(
                    isLoading = true
                )
            }
            //Paramos la ejecucion durante 3s SOLO EN ESTE HILO
            //La app sigue funcionando
            delay(5_000)

            _uiState.update { estadoActual ->
                estadoActual.copy(
                    isLoading = false
                )
            }

            // Lambda asincrona para recuperar un dato que no es instantaneo
            val result: Deferred<String> = async {
                getSitioName(1)
            }
            //Esperamos hasta recibir respuesta con await
            val sitioName = result.await()

            Log.d("SITIO NAME", sitioName)

        }
    }


    suspend fun getSitioName(sitioId: Int): String {
        delay(3_000)
        return _uiState.value.sitios.find { sitio -> sitio.id == sitioId }?.nombre.toString()
    }

}