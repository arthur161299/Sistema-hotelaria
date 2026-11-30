import React,{useEffect,useState} from 'react';
import Login from './Login';

import {api,mensagemErro} from './api';

import {LayoutDashboard,Users,BedDouble,ConciergeBell,CalendarDays,CreditCard,Plus,RefreshCw,Trash2,Pencil,CheckCircle2,AlertCircle,Hotel,Menu,X} from 'lucide-react';

const recursos={hospedes:{titulo:'Hóspedes',singular:'hóspede',icon:Users,campos:[['nome','Nome','text'],['cpf','CPF','text'],['email','E-mail','email'],['telefone','Telefone','text']]},quartos:{titulo:'Quartos',singular:'quarto',icon:BedDouble,campos:[['numero','Número','text'],['tipo','Tipo','text'],['valorDiaria','Valor da diária (R$)','number'],['status','Status','select',['DISPONIVEL','MANUTENCAO','INDISPONIVEL']]]},servicos:{titulo:'Serviços',singular:'serviço',icon:ConciergeBell,campos:[['nome','Nome','text'],['descricao','Descrição','text'],['preco','Preço (R$)','number']]}};

const menus=[['dashboard','Visão geral',LayoutDashboard],...Object.entries(recursos).map(([id,r])=>[id,r.titulo,r.icon]),['reservas','Reservas',CalendarDays],['pagamentos','Pagamentos',CreditCard]];

const dinheiro=v=>Number(v??0).toLocaleString('pt-BR',{style:'currency',currency:'BRL'});

function Campo({nome,label,tipo='text',opcoes,valor,onChange,required=true}){return <label className="campo"><span>{label}</span>{tipo==='select'?<select required={required} value={valor??''} onChange={e=>onChange(e.target.value)}><option value="">Selecione...</option>{(opcoes||[]).map(o=><option key={o.value??o} value={o.value??o}>{o.label??o}</option>)}</select>:<input required={required} type={tipo} step={tipo==='number'?'0.01':undefined} min={tipo==='number'?'0':undefined} value={valor??''} onChange={e=>onChange(e.target.value)}/>}</label>}

function Dashboard({ onLogout }){const [aba,setAba]=useState('dashboard');const [dados,setDados]=useState({hospedes:[],quartos:[],servicos:[],reservas:[],pagamentos:[]});const [carregando,setCarregando]=useState(false);const [erro,setErro]=useState('');const [sucesso,setSucesso]=useState('');const [modal,setModal]=useState(false);const [edicao,setEdicao]=useState(null);const [form,setForm]=useState({});const [menuAberto,setMenuAberto]=useState(false);

async function carregar(){setCarregando(true);setErro('');const chaves=Object.keys(dados);const resultados=await Promise.allSettled(chaves.map(k=>api.get('/'+k)));const novos={};const falhas=[];resultados.forEach((r,i)=>{novos[chaves[i]]=r.status==='fulfilled'?(Array.isArray(r.value.data)?r.value.data:[]):[];if(r.status==='rejected')falhas.push(chaves[i]);});setDados(novos);if(falhas.length)setErro('Não foi possível carregar: '+falhas.join(', ')+'. Verifique o backend e o terminal.');setCarregando(false)}

useEffect(()=>{carregar()},[]);

function navegar(id){setAba(id);setMenuAberto(false);setErro('');setSucesso('')}

function abrir(novo=null){setEdicao(novo);setForm(novo?{...novo}:{status:'DISPONIVEL',servicosIds:[],quartosIds:[],dataEntrada:'',dataSaida:'',formaPagamento:'PIX'});setModal(true);setErro('');setSucesso('')}

function fechar(){setModal(false);setEdicao(null)}

async function salvar(e){e.preventDefault();setErro('');try{if(recursos[aba]){const campos=recursos[aba].campos;const payload=Object.fromEntries(campos.map(([nome,,tipo])=>[nome,tipo==='number'?Number(form[nome]):form[nome]]));if(edicao)await api.put(`/${aba}/${edicao.id}`,payload);else await api.post('/'+aba,payload)}else if(aba==='reservas'){if(dias<=0) throw new Error('A saída deve ser posterior à entrada.');await api.post('/reservas',{hospedeId:Number(form.hospedeId),quartosIds:(form.quartosIds||[]).map(Number),servicosIds:(form.servicosIds||[]).map(Number),dataEntrada:form.dataEntrada,dataSaida:form.dataSaida})}else if(aba==='pagamentos'){if(!reservaSelecionada || reservaSelecionada.status==='CANCELADA' || saldo(reservaSelecionada)<=0) throw new Error('Selecione uma reserva com saldo pendente.');await api.post('/pagamentos',{reservaId:Number(form.reservaId),valor:saldo(reservaSelecionada),formaPagamento:form.formaPagamento})}fechar();setSucesso('Operação realizada com sucesso!');await carregar()}catch(ex){setErro(mensagemErro(ex))}}

async function excluir(item){if(!window.confirm(`Excluir ${recursos[aba].singular} ${item.nome??item.numero}?`))return;try{await api.delete(`/${aba}/${item.id}`);setSucesso('Registro excluído.');await carregar()}catch(ex){setErro(mensagemErro(ex))}}

async function cancelar(item){if(!window.confirm(`Cancelar a reserva #${item.id}?`))return;try{await api.patch(`/reservas/${item.id}/cancelar`);setSucesso('Reserva cancelada.');await carregar()}catch(ex){setErro(mensagemErro(ex))}}

const centavos = v => Math.round(Number(v || 0) * 100);
const dias = form.dataEntrada && form.dataSaida ? Math.max(0, Math.round((new Date(form.dataSaida) - new Date(form.dataEntrada)) / 86400000)) : 0;
const diaria = dados.quartos.filter(q => (form.quartosIds || []).map(String).includes(String(q.id))).reduce((t,q) => t + centavos(q.valorDiaria), 0);
const extras = dados.servicos.filter(s => (form.servicosIds || []).map(String).includes(String(s.id))).reduce((t,s) => t + centavos(s.preco), 0);
const totalReserva = (diaria * dias + extras) / 100;
const pago = r => dados.pagamentos.filter(p => String(p.reservaId) === String(r.id) && p.status === 'APROVADO').reduce((t,p) => t + centavos(p.valor), 0);
const saldo = r => Math.max(0, centavos(r.valorTotal) - pago(r)) / 100;
const reservaSelecionada = dados.reservas.find(r => String(r.id) === String(form.reservaId));
const resumoStyle = {background:'#f4f7fb',border:'1px solid #dce5f1',borderRadius:10,padding:16,display:'grid',gap:8};
const campoForm=(nome,label,tipo='text',opcoes,required=true)=><Campo key={nome} nome={nome} label={label} tipo={tipo} opcoes={opcoes} required={required} valor={form[nome]} onChange={v=>setForm(p=>({...p,[nome]:v}))}/>;

const nomeHospede=id=>dados.hospedes.find(x=>x.id===id)?.nome||`Hóspede #${id}`;

return <div className="app"><aside className={'sidebar '+(menuAberto?'aberta':'')}><div className="marca"><div className="marcaIcon"><Hotel size={24}/></div><div><strong>Hotelaria</strong><small>PAINEL DE GESTÃO</small></div></div><div className="grupoMenu">MENU PRINCIPAL</div><nav>{menus.map(([id,nome,Icon])=><button key={id} className={'navItem '+(aba===id?'ativo':'')} onClick={()=>navegar(id)}><Icon size={19}/>{nome}</button>)}</nav><div className="sidebarRodape"><span className="bolinha"/> API Spring Boot · porta 8080</div></aside><div className="conteudo"><header className="topbar"><button className="menuMobile" onClick={()=>setMenuAberto(!menuAberto)}>{menuAberto?<X/>:<Menu/>}</button><div className="breadcrumb">Sistema de Hotelaria <span>/</span> <strong>{aba==='dashboard'?'Visão geral':recursos[aba]?.titulo|| (aba==='reservas'?'Reservas':'Pagamentos')}</strong></div><button className="botao secundario" onClick={onLogout}>Sair</button></header><main><div className="cabecalho"><div><div className="eyebrow">ADMINISTRAÇÃO DO HOTEL</div><h1>{aba==='dashboard'?'Visão geral':recursos[aba]?.titulo|| (aba==='reservas'?'Reservas':'Pagamentos')}</h1><p>{aba==='dashboard'?'Acompanhe os principais números da operação.':'Gerencie os registros do sistema em um só lugar.'}</p></div><div className="acoes"><button className="botao secundario" onClick={carregar} disabled={carregando}><RefreshCw size={16}/>{carregando?'Atualizando...':'Atualizar'}</button>{aba!=='dashboard'&&<button className="botao primario" onClick={()=>abrir()}><Plus size={17}/>{aba==='reservas'?'Nova reserva':aba==='pagamentos'?'Novo pagamento':'Novo cadastro'}</button>}</div></div>{erro&&<div className="alerta erro"><AlertCircle size={18}/><span>{erro}</span><button onClick={()=>setErro('')}><X size={15}/></button></div>}{sucesso&&<div className="alerta ok"><CheckCircle2 size={18}/><span>{sucesso}</span><button onClick={()=>setSucesso('')}><X size={15}/></button></div>}

{aba==='dashboard'?<><div className="metricas">{[['Hóspedes cadastrados',dados.hospedes.length,Users],['Quartos cadastrados',dados.quartos.length,BedDouble],['Reservas totais',dados.reservas.length,CalendarDays],['Pagamentos registrados',dados.pagamentos.length,CreditCard]].map(([titulo,valor,Icon])=><div className="metrica" key={titulo}><div className="metricaTopo"><span>{titulo}</span><div className="iconeMetrica"><Icon size={20}/></div></div><strong>{valor}</strong><small>Registros no sistema</small></div>)}</div><div className="painel"><div className="painelTopo"><div><h2>Reservas recentes</h2><p>Últimas reservas cadastradas</p></div><button className="link" onClick={()=>navegar('reservas')}>Ver todas</button></div><div className="tabelaWrap"><table><thead><tr><th>Reserva</th><th>Hóspede</th><th>Entrada</th><th>Status</th><th>Total</th></tr></thead><tbody>{dados.reservas.slice(-5).reverse().map(r=><tr key={r.id}><td className="destaque">#{r.id}</td><td>{nomeHospede(r.hospedeId)}</td><td>{r.dataEntrada}</td><td><span className={'status '+(r.status==='CANCELADA'?'cancelada':'confirmada')}>{r.status}</span></td><td>{dinheiro(r.valorTotal)}</td></tr>)}</tbody></table>{!dados.reservas.length&&<div className="vazio">Nenhuma reserva cadastrada ainda.</div>}</div></div></>:recursos[aba]?<div className="painel"><div className="painelTopo"><div><h2>Lista de {recursos[aba].titulo.toLowerCase()}</h2><p>{dados[aba].length} registro(s) encontrado(s)</p></div></div><div className="tabelaWrap"><table><thead><tr><th>ID</th>{recursos[aba].campos.map(([nome,label])=><th key={nome}>{label}</th>)}<th>Ações</th></tr></thead><tbody>{dados[aba].map(item=><tr key={item.id}><td className="destaque">#{item.id}</td>{recursos[aba].campos.map(([nome,,tipo])=><td key={nome}>{tipo==='number'?dinheiro(item[nome]):item[nome]}</td>)}<td><div className="linhaAcoes"><button title="Editar" onClick={()=>abrir(item)}><Pencil size={16}/></button><button title="Excluir" onClick={()=>excluir(item)} className="perigo"><Trash2 size={16}/></button></div></td></tr>)}</tbody></table>{!dados[aba].length&&<div className="vazio">Nenhum registro encontrado. Clique em “Novo cadastro”.</div>}</div></div>:aba==='reservas'?<div className="painel"><div className="painelTopo"><div><h2>Reservas cadastradas</h2><p>{dados.reservas.length} reserva(s) encontrada(s)</p></div></div><div className="tabelaWrap"><table><thead><tr><th>ID</th><th>Hóspede</th><th>Entrada</th><th>Saída</th><th>Quartos</th><th>Serviços</th><th>Valor</th><th>Status</th><th>Ação</th></tr></thead><tbody>{dados.reservas.map(r=><tr key={r.id}><td className="destaque">#{r.id}</td><td>{nomeHospede(r.hospedeId)}</td><td>{r.dataEntrada}</td><td>{r.dataSaida}</td><td>{(r.quartosIds||[]).join(', ')||'—'}</td><td>{(r.servicosIds||[]).join(', ')||'—'}</td><td>{dinheiro(r.valorTotal)}</td><td><span className={'status '+(r.status==='CANCELADA'?'cancelada':'confirmada')}>{r.status}</span></td><td>{r.status!=='CANCELADA'&&<button className="cancelar" onClick={()=>cancelar(r)}>Cancelar</button>}</td></tr>)}</tbody></table>{!dados.reservas.length&&<div className="vazio">Nenhuma reserva cadastrada.</div>}</div></div>:<div className="painel"><div className="painelTopo"><div><h2>Pagamentos registrados</h2><p>{dados.pagamentos.length} pagamento(s) encontrado(s)</p></div></div><div className="tabelaWrap"><table><thead><tr><th>ID</th><th>Reserva</th><th>Valor</th><th>Forma</th><th>Data</th><th>Status</th></tr></thead><tbody>{dados.pagamentos.map(p=><tr key={p.id}><td className="destaque">#{p.id}</td><td>#{p.reservaId}</td><td>{dinheiro(p.valor)}</td><td>{p.formaPagamento}</td><td>{p.dataPagamento}</td><td><span className="status confirmada">{p.status}</span></td></tr>)}</tbody></table>{!dados.pagamentos.length&&<div className="vazio">Nenhum pagamento registrado.</div>}</div></div>}</main></div>

{modal&&<div className="modalFundo" onClick={fechar}><div className="modal" onClick={e=>e.stopPropagation()}><div className="modalTopo"><div><h2>{edicao?'Editar '+recursos[aba]?.singular:aba==='reservas'?'Nova reserva':aba==='pagamentos'?'Novo pagamento':'Cadastrar '+recursos[aba]?.singular}</h2><p>Preencha os dados abaixo.</p></div><button onClick={fechar}><X size={20}/></button></div><form onSubmit={salvar} className="formulario">{erro && <div className="alerta erro">{erro}</div>}{recursos[aba]?recursos[aba].campos.map(([nome,label,tipo,opcoes])=>campoForm(nome,label,tipo,opcoes?.map(v=>({value:v,label:v})))):aba==='reservas'?<>{campoForm('hospedeId','Hóspede','select',dados.hospedes.map(h=>({value:h.id,label:`${h.nome} (#${h.id})`})))}<label className="campo"><span>Quartos (selecione um ou mais)</span><select multiple required value={(form.quartosIds||[]).map(String)} onChange={e=>setForm(p=>({...p,quartosIds:[...e.target.selectedOptions].map(o=>o.value)}))}>{dados.quartos.map(q=><option key={q.id} value={q.id}>{q.numero} · {q.tipo} · {dinheiro(q.valorDiaria)} · {q.status}</option>)}</select><small>Segure Ctrl (Windows) ou Cmd (Mac) para selecionar vários.</small></label><label className="campo"><span>Serviços extras (opcional)</span><select multiple value={(form.servicosIds||[]).map(String)} onChange={e=>setForm(p=>({...p,servicosIds:[...e.target.selectedOptions].map(o=>o.value)}))}>{dados.servicos.map(s=><option key={s.id} value={s.id}>{s.nome} · {dinheiro(s.preco)}</option>)}</select><small>Segure Ctrl ou Cmd para selecionar vários.</small></label>{campoForm('dataEntrada','Data de entrada','date')}{campoForm('dataSaida','Data de saída','date')}
<div style={resumoStyle}>
<strong>Resumo da reserva</strong>
<span>Diárias: {dias}</span>
<span>Quartos por diária: {dinheiro(diaria/100)}</span>
<span>Subtotal dos quartos: {dinheiro(diaria*dias/100)}</span>
<span>Serviços extras: {dinheiro(extras/100)}</span>
<strong style={{fontSize:20,color:'#17643b'}}>Total estimado: {dinheiro(totalReserva)}</strong>
<small>O valor definitivo será calculado pelo servidor.</small>
</div></>:<>{campoForm('reservaId','Reserva','select',dados.reservas.filter(r=>r.status!=='CANCELADA' && saldo(r)>0).map(r=>({value:r.id,label:`Reserva #${r.id} · ${nomeHospede(r.hospedeId)} · ${dinheiro(r.valorTotal)}`})))}{reservaSelecionada && <div style={resumoStyle}>
<span>Total da reserva: {dinheiro(reservaSelecionada.valorTotal)}</span>
<span>Já pago: {dinheiro(pago(reservaSelecionada)/100)}</span>
<strong style={{fontSize:20,color:'#17643b'}}>Valor a pagar: {dinheiro(saldo(reservaSelecionada))}</strong>
</div>}
{!dados.reservas.some(r=>r.status!=='CANCELADA' && saldo(r)>0) && <small>Nenhuma reserva com saldo pendente.</small>}
{campoForm('formaPagamento','Forma de pagamento','select',['PIX','CARTAO','DINHEIRO','TRANSFERENCIA'].map(v=>({value:v,label:v})))}</>}<div className="modalAcoes"><button type="button" className="botao secundario" onClick={fechar}>Voltar</button><button type="submit" className="botao primario" disabled={(aba==='pagamentos' && (!reservaSelecionada || saldo(reservaSelecionada)<=0)) || (aba==='reservas' && dias<=0)}>{edicao?'Salvar alterações':'Cadastrar'}</button></div></form></div></div>}</div>}

function App() {
    const [token, setToken] = useState(() => sessionStorage.getItem('token'));

    function sair() {
        sessionStorage.removeItem('token');
        setToken(null);
    }

    if (!token) {
        return <Login onLogin={setToken} />;
    }

    return <Dashboard onLogout={sair} />;
}

export default App;
