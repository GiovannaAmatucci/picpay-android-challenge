package com.giovanna.amatucci.desafio_android_picpay.util

object LogMessages {
    // Repository - Fluxo Principal
    const val REPO_GET_USERS_START = "getUsers iniciado | forceRefresh: %b"
    const val REPO_CACHE_SUCCESS = "Exibindo dados do CACHE LOCAL (Single Source of Truth)"
    const val REPO_NETWORK_START = "Buscando dados da Internet..."
    const val REPO_NETWORK_SUCCESS = "Network SUCCESS: Atualizando banco de dados local"
    const val REPO_NETWORK_FAILURE = "Refresh falhou, usando cache antigo. Erro: %s"
    const val REPO_API_ERROR = "API Erro: %s"

    // Repository - Cache e Fallback
    const val REPO_FALLBACK_SUCCESS = "FALLBACK: Usando cache existente devido a erro na rede"
    const val REPO_CRITICAL_ERROR = "CRITICAL: Falha na rede e sem cache disponível"


    // API - Network Flows
    const val API_DATA_MAPPED = "API Success: Mapeamento de dados bem-sucedido"
    const val API_GET_USERS_ERROR = " Erro de servidor. Status: %d"
    const val API_GET_USERS_CLIENT_EXCEPTION = "Falha na requisição (ClientException): %s"
    const val API_GET_USERS_IO_EXCEPTION = " Falha de conexão/IO: %s"

    const val API_GET_USERS_NETWORK_ERROR = "Sem conexão: Host desconhecido"
    const val API_GET_USERS_CONNECT_EXCEPTION = "Sem conexão: Falha ao conectar"
    const val API_GET_USERS_EXCEPTION = "Erro inesperado: %s"

    // ViewModel
    const val VM_INIT = " Inicializada"
    const val VM_PROCESS_START = "Iniciando loadUsers (isRefresh: %b)"
    const val VM_STATE_LOADING = "Estado LOADING emitido"
    const val VM_STATE_SUCCESS = "Estado SUCCESS emitido | Itens: %d"
    const val VM_STATE_ERROR = "Estado ERROR emitido | Erro: %s"
    const val VM_STATE_EMPTY = "Estado EMPTY emitido"
    const val VM_STATE_EXCEPTION = "Erro crítico na ViewModel"

    const val VM_STATE_LOADING_NETWORK = "Internet Conectada: Atualizando lista..."

    const val VM_STATE_NETWORK_FAILURE = "Internet Perdida"
}

object TAG {
    const val PICPAY_API_TAG = "PicPayApi"
    const val NET_TAG = "PicPayNetwork"
    const val REPO_TAG = "ContactsRepository"
    const val CONTACTS_VM_TAG = "ContactsViewModel"
}