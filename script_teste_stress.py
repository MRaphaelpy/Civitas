import requests
import random
import time
import threading
from concurrent.futures import ThreadPoolExecutor

BASE_URL = "http://localhost:8081/api/v1/ocorrencias"

TIPOS = ["ILUMINACAO", "ALAGAMENTO", "LIXO", "ANIMAL", "BURACO", "VAZAMENTO"]

# Variáveis globais de metrificação
sucessos = 0
falhas = 0
tempos = []
lock = threading.Lock()
ativo = True

def gerar_payload():
    return {
        "descricao": f"Incidente crítico de estresse reportado automaticamente {random.randint(1, 1000000)}",
        "tipo": random.choice(TIPOS),
        
        # Gera pontos aleatórios de SP para lotar o mapa de dados
        "latitude": random.uniform(-24.0, -23.0),
        "longitude": random.uniform(-46.8, -46.2),
        "telefoneUsuario": f"55119{random.randint(10000000, 99999999)}"
    }

def realizar_requisicao():
    global sucessos, falhas, tempos
    
    # ESTRATÉGIA DE PESO:
    # 85% Cadastro de dados pesados no Banco via POST
    # 15% Seleção massiva de dados usando Raio ou Paginacao (Isso gasta muita RAM)
    escolha = random.random()
    inicio = time.time()
    
    try:
        if escolha < 0.85:
            res = requests.post(BASE_URL, json=gerar_payload(), timeout=15)
        else:
            if random.random() < 0.5:
                # Retornar muitos dados da paginação
                res = requests.get(f"{BASE_URL}?size=200", timeout=15)
            else:
                # Processamento geográfico pesado pra CPU do banco de dados
                res = requests.get(f"{BASE_URL}/geo/raio?lat=-23.55&lon=-46.63&raioKm=50", timeout=15)
                
        duracao = time.time() - inicio
        
        with lock:
            if res.status_code in [200, 201]:
                sucessos += 1
            else:
                falhas += 1
            tempos.append(duracao)
            
    except Exception as e: # Timeout ou Servidor rejeitou a conexão por exaustão
        with lock:
            falhas += 1
            tempos.append(time.time() - inicio)

def log_periodico(tempo_inicio):
    while ativo:
        time.sleep(2)
        agora = time.time()
        decorrido = agora - tempo_inicio
        with lock:
            s_atual = sucessos
            f_atual = falhas
            reqs = s_atual + f_atual
            
        rps = reqs / decorrido if decorrido > 0 else 0
        print(f"[🔥 MONITOR] {decorrido:.1f}s | RPS Atual: {rps:.1f} chamadas/seg | Feito: {reqs} | Sucesso: {s_atual} | Falha: {f_atual}")

def rodar_teste_pesado(total_requisicoes, num_threads):
    global ativo
    ativo = True
    print(f"\n=======================================================")
    print(f"☢️  INICIANDO TESTE NUCLEAR DE ESTRESSE (DDOS do Bem) ☢️")
    print(f"=======================================================")
    print(f"Alvo: {BASE_URL}")
    print(f"Carga Total a enviar: {total_requisicoes} Requisições")
    print(f"Usuários Simultâneos (Threads): {num_threads}\n")
    
    # Confere se a API está de pé antes do ataque
    try:
        requests.get("http://localhost:8081/actuator/health", timeout=3)
    except:
        print("[ERRO] A API está fora do ar. Ligue-a antes de rodar o teste de Carga.")
        return

    tempo_inicio = time.time()
    
    # Mostra log rodando na tela as escondidas
    thread_monitor = threading.Thread(target=log_periodico, args=(tempo_inicio,), daemon=True)
    thread_monitor.start()

    # Bombardeio (Pool de Threads)
    with ThreadPoolExecutor(max_workers=num_threads) as executor:
        # Lança todas as ordens de execução concorrentes
        futures = [executor.submit(realizar_requisicao) for _ in range(total_requisicoes)]
        
        # Espera silenciosamente todos os workers terminarem o bombardeio
        for f in futures:
            f.result()
            
    ativo = False
    
    tempo_final = time.time()
    tempo_decorrido = tempo_final - tempo_inicio
    
    print("\n" + "="*50)
    print("📈 RESULTADO FINAL DA DESTRUIÇÃO")
    print("="*50)
    print(f"Tempo total resistido: {tempo_decorrido:.2f} segundos")
    print(f"✅ Total Sucessos (API Aguentou): {sucessos}")
    print(f"❌ Total Falhas (API Engasgou/Derrubou): {falhas}")
    
    if tempos:
        print(f"⏱️ Tempo Médio de Resposta: {sum(tempos)/len(tempos):.4f}s")
        print(f"🐢 Pior Tempo (Mais Lento): {max(tempos):.4f}s")
        print(f"⚡ Melhor Tempo (Mais Rápido): {min(tempos):.4f}s")
        rps_final = (sucessos + falhas) / tempo_decorrido
        print(f"\n🚀 TAXA MÉDIA GLOBAL DE COMBATE (RPS): {rps_final:.2f} req/s")
    print("=======================================================\n")

if __name__ == "__main__":
    # ----------------------------------------------------
    # ATENÇÃO! CONFIGURAÇÃO DA CARGA AQUI
    # O Tomcat tem um limite por padrão de 200 conexões
    # Testar com num_threads=250 vai garantir que ele tenha que colocar gente na fila
    # ----------------------------------------------------
    CARGA_TOTAL_DE_REQUISICOES = 5000
    USUARIOS_SIMULTANEOS = 250
    
    rodar_teste_pesado(total_requisicoes=CARGA_TOTAL_DE_REQUISICOES, num_threads=USUARIOS_SIMULTANEOS)
