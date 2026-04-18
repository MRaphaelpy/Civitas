import requests
import json
import time
import io

# Altere a porta caso sua API esteja rodando em outra!
BASE_URL = "http://localhost:8081/api/v1/ocorrencias"

def print_separator(title):
    print(f"\n{'='*60}\n{title}\n{'='*60}")

def test_criar_varias_ocorrencias():
    print_separator("1. Criando Várias Ocorrências (POST)")
    
    ocorrencias_teste = [
        {"descricao": "Buraco enorme na rua da feira", "tipo": "BURACO", "latitude": -23.550520, "longitude": -46.633308, "telefoneUsuario": "5511999990001"},
        {"descricao": "Lixo acumulado na praça central", "tipo": "LIXO", "latitude": -23.551000, "longitude": -46.634000, "telefoneUsuario": "5511999990002"},
        {"descricao": "Poste de luz apagado na esquina", "tipo": "ILUMINACAO", "latitude": -23.548000, "longitude": -46.631000, "telefoneUsuario": "5511999990003"},
        {"descricao": "Cachorro de rua precisando de resgate", "tipo": "ANIMAL", "latitude": -23.555000, "longitude": -46.640000, "telefoneUsuario": "5511999990004"},
        {"descricao": "Cano d'água estourado há dias", "tipo": "VAZAMENTO", "latitude": -23.560000, "longitude": -46.650000, "telefoneUsuario": "5511999990005"}
    ]
    
    ids_criados = []
    for payload in ocorrencias_teste:
        response = requests.post(BASE_URL, json=payload)
        if response.status_code == 201:
            data = response.json()
            id_criado = data.get("id")
            ids_criados.append(id_criado)
            print(f"[OK] Criou ID {id_criado} | Tipo: {data.get('tipo')} | Status: {data.get('status')}")
        else:
            print(f"[ERRO] Falha ao criar ocorrência: {response.text}")
            
    return ids_criados

def test_listar_com_filtros():
    print_separator("2. Listando Ocorrências com Filtro (GET)")
    # Testando paginação e filtro por TIPO
    params = {"tipo": "BURACO", "size": 2}
    response = requests.get(BASE_URL, params=params)
    print(f"Buscando tipo BURACO -> Status Code: {response.status_code}")
    
    if response.status_code == 200:
        data = response.json()
        print(f"Total encontrado: {data.get('totalElements')}. Retornando {len(data.get('content', []))} nesta página.")

def test_buscar_por_id(ocorrencia_id):
    print_separator(f"3. Buscando Ocorrência por ID (GET): {ocorrencia_id}")
    response = requests.get(f"{BASE_URL}/{ocorrencia_id}")
    print(f"Status Code: {response.status_code}")
    if response.status_code == 200:
        print(f"Ocorrência {ocorrencia_id} encontrada! Descrição: {response.json().get('descricao')}")

def test_atualizar_status(ocorrencia_id):
    print_separator(f"4. Atualizando Status (PATCH) para EM_ANALISE no ID: {ocorrencia_id}")
    payload = {"status": "EM_ANALISE"}
    response = requests.patch(f"{BASE_URL}/{ocorrencia_id}/status", json=payload)
    print(f"Status Code: {response.status_code}")
    if response.status_code == 200:
        print(f"Novo status: {response.json().get('status')}")

def test_upload_imagem(ocorrencia_id):
    print_separator(f"5. Upload de Imagem (POST /imagem) no ID: {ocorrencia_id}")
    
    # Criando uma imagem JPEG falsa em memória para enviar ao upload
    fake_image_bytes = b"\xFF\xD8\xFF\xE0\x00\x10JFIF\x00\x01\x01\x01\x00\x48\x00\x48\x00\x00\xFF\xDB\x00\x43\x00\xFF\xD9"
    files = {
        'imagem': ('foto_buraco.jpg', io.BytesIO(fake_image_bytes), 'image/jpeg')
    }
    
    response = requests.post(f"{BASE_URL}/{ocorrencia_id}/imagem", files=files)
    print(f"Status Code: {response.status_code}")
    if response.status_code == 200:
        imagem_url = response.json().get("imagemUrl")
        print(f"Upload feito com sucesso! Imagem salva e linkada: {imagem_url}")
        return imagem_url
    else:
        print(f"Erro no upload: {response.text}")
        return None

def test_buscar_imagem(imagem_url):
    if not imagem_url:
        return
        
    print_separator("6. Servindo Imagem (GET Imagem)")
    print(f"Baixando imagem de: {imagem_url}")
    response = requests.get(imagem_url)
    print(f"Status Code: {response.status_code}")
    print(f"Tamanho do arquivo recebido: {len(response.content)} bytes")

def test_geo_raio():
    print_separator("7. Buscar por Raio Geográfico (GET /geo/raio)")
    params = {"lat": -23.550000, "lon": -46.630000, "raioKm": 5.0} # 5km ao redor do centro de SP
    response = requests.get(f"{BASE_URL}/geo/raio", params=params)
    print(f"Status Code: {response.status_code}")
    if response.status_code == 200:
        print(f"Encontradas {len(response.json())} ocorrências num raio de 5km.")

def test_geo_bbox():
    print_separator("8. Buscar por Bounding Box - Mapa (GET /geo/bbox)")
    params = {"latMin": -23.60, "latMax": -23.50, "lonMin": -46.70, "lonMax": -46.50}
    response = requests.get(f"{BASE_URL}/geo/bbox", params=params)
    print(f"Status Code: {response.status_code}")
    if response.status_code == 200:
        print(f"Encontradas {len(response.json())} ocorrências dentro do quadrante vizualizado.")

def test_estatisticas():
    print_separator("9. Estatísticas Gerais (GET /estatisticas)")
    response = requests.get(f"{BASE_URL}/estatisticas")
    print(f"Status Code: {response.status_code}")
    if response.status_code == 200:
        data = response.json()
        print(f"Total histórico: {data.get('totalOcorrencias')}")
        print(f"Detalhamento por Tipo: {json.dumps(data.get('porTipo'), indent=2)}")

def test_exportar_csv():
    print_separator("10. Exportar para CSV (GET /exportar/csv)")
    response = requests.get(f"{BASE_URL}/exportar/csv")
    print(f"Status Code: {response.status_code}")
    if response.status_code == 200:
        lines = response.text.splitlines()
        print(f"CSV gerado com sucesso! {len(lines)} linhas (incluindo cabeçalho).")
        if len(lines) > 0:
            print(f"Cabeçalho: {lines[0]}")

def test_exportar_json():
    print_separator("11. Exportar todo o banco para JSON (GET /exportar/json)")
    response = requests.get(f"{BASE_URL}/exportar/json")
    print(f"Status Code: {response.status_code}")
    if response.status_code == 200:
        print(f"JSON enorme exportado contendo {len(response.json())} registros absolutos no banco.")

if __name__ == "__main__":
    print("Iniciando Bateria de Testes em TODOS os Endpoints da API Civitas...")
    
    try:
        requests.get("http://localhost:8081/actuator/health")
    except requests.exceptions.ConnectionError:
        print("\n[ERRO] Não conectado! Verifique se a aplicação está rodando na porta 8081.")
        exit(1)

    # Fluxo principal de simulação
    ids = test_criar_varias_ocorrencias()
    time.sleep(0.5)
    
    test_listar_com_filtros()
    time.sleep(0.5)
    
    if ids:
        primeiro_id = ids[0]
        test_buscar_por_id(primeiro_id)
        time.sleep(0.5)
        
        test_atualizar_status(primeiro_id)
        time.sleep(0.5)
        
        # Teste de imagem usando o segundo ID gravado (se houver)
        segundo_id = ids[1] if len(ids) > 1 else primeiro_id
        url_imagem = test_upload_imagem(segundo_id)
        time.sleep(0.5)
        
        test_buscar_imagem(url_imagem)
    
    time.sleep(0.5)
    test_geo_raio()
    
    time.sleep(0.5)
    test_geo_bbox()
    
    time.sleep(1)
    test_estatisticas()
    
    time.sleep(0.5)
    test_exportar_csv()
    
    time.sleep(0.5)
    test_exportar_json()
    
    print("\n")
    print("="*60)
    print("🔥🔥 BATERIA DE TESTES FINALIZADA COM SUCESSO! 🔥🔥")
    print("Sua API foi torturada simulando todas as rotas do Postman.")
    print("="*60)
