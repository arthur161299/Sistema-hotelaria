import axios from 'axios';

export const api = axios.create({
    baseURL: '/api',
    timeout: 12000
});

// Enviar o token JWT nas requisicoes
api.interceptors.request.use(config => {
    const token = sessionStorage.getItem('token');

    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
});

// Identificar erros sem recarregar a pagina
api.interceptors.response.use(
    response => response,
    erro => {
        console.error('Erro na API:', {
            rota: erro.config?.url,
            status: erro.response?.status
        });

        return Promise.reject(erro);
    }
);

export function mensagemErro(erro) {
    const dados = erro.response?.data;

    return (
        (typeof dados === 'string' && dados) ||
        dados?.message ||
        dados?.detail ||
        (erro.response
            ? `Erro HTTP ${erro.response.status}`
            : 'Não foi possível conectar ao backend.')
    );
}