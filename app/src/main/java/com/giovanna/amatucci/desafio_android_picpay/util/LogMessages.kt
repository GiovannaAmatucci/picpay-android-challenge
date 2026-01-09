package com.giovanna.amatucci.desafio_android_picpay.util

object LogMessages {
    // Repository - Fluxo Principal
    const val REPO_GET_USERS_START = "getUsers iniciado | forceRefresh: %b"
    const val REPO_CACHE_SUCCESS = "Exibindo dados do CACHE LOCAL (Single Source of Truth)"
    const val REPO_NETWORK_START = "Buscando dados da NETWORK..."
    const val REPO_NETWORK_SUCCESS = "Network SUCCESS: Atualizando banco de dados local"
    const val REPO_NETWORK_FAILURE = "Network FAILURE: Resposta da API não foi sucesso"

    // Repository - Cache e Fallback
    const val REPO_FETCH_CACHE_SUCCESS = "Dados carregados com sucesso do BANCO após atualização"
    const val REPO_FETCH_CACHE_ERROR = "Erro: Banco de dados vazio mesmo após tentativa de rede"
    const val REPO_FALLBACK_SUCCESS = "FALLBACK: Usando cache existente devido a erro na rede"
    const val REPO_CRITICAL_ERROR = "CRITICAL: Falha na rede e sem cache disponível"

    // API - Network Flows
    const val API_DATA_MAPPED = "API Success: Mapeamento de dados bem-sucedido"
    const val API_GET_USERS_ERROR = " Erro de servidor. Status: %d"
    const val API_GET_USERS_CLIENT_EXCEPTION = "Falha na requisição (ClientException): %s"
    const val API_GET_USERS_IO_EXCEPTION = " Falha de conexão/IO: %s"
    const val API_GET_USERS_EXCEPTION = "Erro inesperado: %s"

    // ViewModel
    const val VM_INIT = "ContactsViewModel: Inicializada"
    const val VM_PROCESS_START = "ContactsViewModel: Iniciando loadUsers (isRefresh: %b)"
    const val VM_STATE_LOADING = "ContactsViewModel: Estado LOADING emitido"
    const val VM_STATE_SUCCESS = "ContactsViewModel: Estado SUCCESS emitido | Itens: %d"
    const val VM_STATE_ERROR = "ContactsViewModel: Estado ERROR emitido | Erro: %s"
    const val VM_STATE_EMPTY = "ContactsViewModel: Estado EMPTY emitido"
}

object TAG {
    const val PICPAY_API_TAG = "PicPayApi"
    const val NET_TAG = "PicPayNetwork"
    const val REPO_TAG = "ContactsRepository"

    const val CONTACTS_VM_TAG = "ContactsViewModel"
}