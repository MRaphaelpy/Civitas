import asyncio
import aiohttp
import random
import time
import sys

BASE_URL = "http://127.0.0.1:8081/api/v1/ocorrencias"
TIPOS = ["ILUMINACAO", "ALAGAMENTO", "LIXO", "ANIMAL", "BURACO", "VAZAMENTO"]

# Estatísticas compartilhadas em memória ram
stats = {"sucessos": 0, "falhas": 0, "req_totais": 0}

def gerar_payload():
    return {
        "descricao": f"Ataque massivo de carga nível TITÃ {random.randint(1, 9999999)}",
        "tipo": random.choice(TIPOS),
        
        # Gera pontos aleatórios englobando uma grande região
        "latitude": random.uniform(-25.0, -22.0),
        "longitude": random.uniform(-48.0, -45.0),
        "telefoneUsuario": f"55119{random.randint(10000000, 99999999)}"
    }

async def realizar_requisicao(session):
    escolha = random.random()
    try:
        if escolha < 0.85:
            # POST: Insere dados para inchar o banco PostgreSQL
            async with session.post(BASE_URL, json=gerar_payload()) as response:
                status = response.status
                await response.read() # Força a ler o corpo para liberar a conexão
        else:
            if random.random() < 0.5:
                # GET pesado Paginado
                async with session.get(f"{BASE_URL}?size=200") as response:
                    status = response.status
                    await response.read()
            else:
                # Cálculo Geográfico Complexo exigido ao Banco e CPU
                async with session.get(f"{BASE_URL}/geo/raio?lat=-23.55&lon=-46.63&raioKm=50") as response:
                    status = response.status
                    await response.read()
                    
        # Grava os resultados
        if status in [200, 201]:
            stats["sucessos"] += 1
        else:
            stats["falhas"] += 1
            
    except Exception as e:
        stats["falhas"] += 1
    finally:
        stats["req_totais"] += 1

async def worker(queue, session):
    # Loop contínuo das formigas cortadeiras
    while True:
        task = await queue.get()
        if task is None:
            break # Ordem de parada
            
        await realizar_requisicao(session)
        queue.task_done()

async def monitor(total, tempo_inicio):
    while stats["req_totais"] < total:
        await asyncio.sleep(2)
        agora = time.time()
        decorrido = agora - tempo_inicio
        reqs = stats["req_totais"]
        rps = reqs / decorrido if decorrido > 0 else 0
        porcentagem = (reqs / total) * 100
        
        print(f"[⏱️ MONITOR] {decorrido:.1f}s | Progresso: {porcentagem:.2f}% ({reqs}/{total}) | RPS: {rps:.1f} | Sucesso: {stats['sucessos']} | Falha/Timeout: {stats['falhas']}")

async def main(total_requisicoes, limite_concorrencia):
    print(f"\n" + "🔥"*25)
    print(" INICIANDO ARMAGEDDON DE TESTES - MILHÕES DE REQUISIÇÕES")
    print(" Tecnologia: asyncio + aiohttp (Assíncrono)")
    print(f" Carga Total de Ataque: {total_requisicoes} disparos")
    print(f" Sockets Simultâneas na Placa de Rede: {limite_concorrencia}")
    print("🔥"*25 + "\n")
    
    # TCPConnector reutiliza conexões! Economiza o tempo do handshake de rede e permite velocidade insana
    connector = aiohttp.TCPConnector(limit=limite_concorrencia, ttl_dns_cache=300)
    
    # Timeouts flexíveis para não dar falso positivo apenas de rede
    timeout = aiohttp.ClientTimeout(total=45)
    
    # Fila de tarefas para disparar
    queue = asyncio.Queue(maxsize=limite_concorrencia * 3)
    
    tempo_inicio = time.time()
    
    # Cria uma sessão única super eficiente e não-bloqueante
    async with aiohttp.ClientSession(connector=connector, timeout=timeout) as session:
        
        # Testa conectividade real primeiro
        try:
             async with session.get("http://127.0.0.1:8081/actuator/health", timeout=5) as res:
                 if res.status != 200:
                     raise Exception()
        except:
             print("[ERRO FATAL] API Offline ou Porta Incorreta! Inicie o Servidor Java primeiro.")
             return
             
        # Inicia a thread de log do display
        monitor_task = asyncio.create_task(monitor(total_requisicoes, tempo_inicio))
        
        # Cria as milhares de threads virtuais do asyncio prontas para atirar
        workers = [asyncio.create_task(worker(queue, session)) for _ in range(limite_concorrencia)]
        
        # Começa a encher a fila até enviar "1_000_000" pacotes para os workers dispararem
        for i in range(total_requisicoes):
            await queue.put(i)
            
        # Espera toda a fila esvaziar (Todas as requisições terminarem)
        await queue.join()
        
        # Manda a pílula de veneno (None) para desligar os workers
        for _ in range(limite_concorrencia):
            await queue.put(None)
            
        await asyncio.gather(*workers)
        monitor_task.cancel()
        
    tempo_final = time.time()
    decorrido = tempo_final - tempo_inicio
    
    print("\n" + "="*50)
    print("💀 RESULTADO FINAL DO BOMBADEIRO (O JAVA DESTRUIU O PC?) 💀")
    print("="*50)
    print(f"Tempo total do ataque resistido: {decorrido:.2f} segundos")
    print(f"✅ Total Sucessos (O Banco Absorveu): {stats['sucessos']}")
    print(f"❌ Total Falhas (Timeouts/Portas esgotadas/Tomcat caiu): {stats['falhas']}")
    
    rps_final = stats['req_totais'] / decorrido
    print(f"\n🚀 TAXA GLOBAL INSANA (RPS): {rps_final:.2f} transações completadas a cada 1 segundo.")
    print("="*50)

if __name__ == "__main__":
    # ========================================================
    # A CARGA FINAL CONFIGURADA PARA 1 MILHÃO DE ATAQUES
    # ========================================================
    CARGA_DE_MILHOES = 1_000_000
    
    # O Windows começa a negar portas TCP (Erro 10055) ou DNS a partir de um valor muito alto.
    # 1000 conexões de rede ativas engasgam qualquer servidor local sem quebrar o Windows.
    CONEXOES_SIMULTANEAS_REDE = 1000
    
    # Correções vitais para a arquitetura do Windows
    if sys.platform == 'win32':
        asyncio.set_event_loop_policy(asyncio.WindowsSelectorEventLoopPolicy())
        
    try:
        asyncio.run(main(total_requisicoes=CARGA_DE_MILHOES, limite_concorrencia=CONEXOES_SIMULTANEAS_REDE))
    except KeyboardInterrupt:
        print("\n\n[!] Ataque cancelado pelo usuário (Aperto de CTRL+C / Interrupção)")
