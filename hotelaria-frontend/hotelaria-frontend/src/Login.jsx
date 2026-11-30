import { useState } from 'react';
import { Hotel, Mail, Lock } from 'lucide-react';
import { api, mensagemErro } from './api';
import './Login.css';

export default function Login({ onLogin }) {
    const [email, setEmail] = useState('');
    const [senha, setSenha] = useState('');
    const [erro, setErro] = useState('');
    const [carregando, setCarregando] = useState(false);

    async function entrar(e) {
        e.preventDefault();
        setErro('');
        setCarregando(true);

        try {
            const resposta = await api.post('/auth/login', {
                email,
                senha
            });

            const token = resposta.data.token;

            if (!token) {
                throw new Error('Token não recebido.');
            }

            sessionStorage.setItem('token', token);

            onLogin(token);

        } catch (ex) {
            setErro(
                ex.response?.status === 401
                    ? 'E-mail ou senha incorretos.'
                    : mensagemErro(ex)
            );
        } finally {
            setCarregando(false);
        }
    }

    return (
        <div className="login-pagina">
            <div className="login-card">

                <div className="login-logo">
                    <Hotel size={36} />
                </div>

                <h1>Hotelaria</h1>

                <p>Sistema de gerenciamento de hotel</p>

                <form onSubmit={entrar}>

                    <label>E-mail</label>

                    <div className="login-input">
                        <Mail size={20} />

                        <input
                            type="email"
                            placeholder="Digite seu e-mail"
                            value={email}
                            onChange={e => setEmail(e.target.value)}
                            required
                        />
                    </div>

                    <label>Senha</label>

                    <div className="login-input">
                        <Lock size={20} />

                        <input
                            type="password"
                            placeholder="Digite sua senha"
                            value={senha}
                            onChange={e => setSenha(e.target.value)}
                            required
                        />
                    </div>

                    {erro && (
                        <div className="login-erro">
                            {erro}
                        </div>
                    )}

                    <button
                        type="submit"
                        disabled={carregando}
                        className="login-botao"
                    >
                        {carregando ? 'Entrando...' : 'Entrar'}
                    </button>

                </form>

                <small>
                    Acesso exclusivo para administradores
                    e funcionários.
                </small>

            </div>
        </div>
    );
}