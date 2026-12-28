#!/usr/bin/env python3
"""Compila e executa os exemplos da Aula 1 (Threads) e confere as saídas.

Uso (a partir da pasta aula-01-threads-e-concorrencia/):
    python3 testes/executar_testes.py            # compila e roda os exemplos da aula
    python3 testes/executar_testes.py --verbose  # mostra também a saída de cada programa

Requisitos: JDK 17+ (testado com o 21) e Python 3.8+.
Os 17 exercícios da Mão na Massa 6 têm repositório próprio (DiegoBessas/poo2_threads), com o seu teste.

Como os programas usam threads, a ORDEM de várias linhas muda de uma execução para outra;
cada verificação confere apenas o que é garantido (mensagens presentes e fim normal do programa).
"""
import glob
import os
import re
import shutil
import subprocess
import sys
import tempfile

AQUI = os.path.dirname(os.path.abspath(__file__))
RAIZ = os.path.dirname(AQUI)
EXERCICIOS = None
EXEMPLOS = os.path.join(RAIZ, "material", "Threads de Exemplo")
FAZ_EXERCICIOS = False
FAZ_EXEMPLOS = True
VERBOSE = "--verbose" in sys.argv

ENV = {k: v for k, v in os.environ.items() if k not in ("JAVA_TOOL_OPTIONS", "_JAVA_OPTIONS")}
ENV["LC_ALL"] = "C.UTF-8"
JOPT = ["-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8"]


def linhas(saida):
    return [l for l in saida.splitlines() if l.strip()]


def contar(saida, trecho):
    return sum(1 for l in saida.splitlines() if trecho in l)


def numeros_em_ordem(saida, esperado):
    achados = [int(l.strip()) for l in saida.splitlines() if re.fullmatch(r"\s*\d+\s*", l)]
    return achados == esperado


# --- verificações por exercício: devolvem lista de mensagens de falha (vazia = ok) ---
def v01(o):
    return [f"falta 'Olá, mundo! ({i})'" for i in range(1, 6) if f"Olá, mundo! ({i})" not in o]

def v02(o):
    return [] if numeros_em_ordem(o, list(range(1, 11))) else ["contagem 1..10 incorreta"]

def v03(o):
    return [] if numeros_em_ordem(o, list(range(0, 21, 2))) else ["pares de 0 a 20 incorretos"]

def v04(o):
    f = []
    if contar(o, "Thread 1: Olá!") != 5: f.append("esperava 5 linhas da Thread 1")
    if contar(o, "Thread 2: Oi!") != 5: f.append("esperava 5 linhas da Thread 2")
    return f

def v05(o):
    f = []
    if "extends Thread" not in o: f.append("falta a execução via extends Thread")
    if "implements Runnable" not in o: f.append("falta a execução via implements Runnable")
    return f

def v06(o):
    esperado = [("Thread A" if i % 2 else "Thread B") + f": {i}" for i in range(1, 11)]
    return [] if [l.strip() for l in linhas(o)] == esperado else ["a alternância A/B (1..10) não foi respeitada"]

def v07(o):
    return [] if "Valor final do contador: 200000" in o and "Valor esperado: 200000" in o else ["contador != 200000 (condição de corrida?)"]

def v08(o):
    return [] if numeros_em_ordem(o, list(range(1, 101))) else ["a contagem 1..100 não saiu completa e em ordem"]

def v09(o):
    prod = [int(m) for m in re.findall(r"Produzido: (\d+)", o)]
    cons = [int(m) for m in re.findall(r"Consumido: (\d+)", o)]
    f = []
    if prod != list(range(1, 11)): f.append(f"produzidos={prod}")
    if cons != list(range(1, 11)): f.append(f"consumidos={cons}")
    return f

def v10(o):
    f = []
    if contar(o, "Documento enviado para a fila") != 6: f.append("esperava 6 documentos enviados")
    if contar(o, "Imprimindo:") != 6: f.append("esperava 6 documentos impressos")
    if "Impressora encerrada." not in o: f.append("falta 'Impressora encerrada.'")
    return f

def v11(o):
    return [] if "Soma total: 1000000" in o and "Soma esperada: 1000000" in o else ["soma da matriz incorreta"]

def v12(o):
    f = []
    if contar(o, "iniciando tarefa") != 10: f.append("esperava 10 inícios")
    if contar(o, "finalizou tarefa") != 10: f.append("esperava 10 términos")
    threads = set(re.findall(r"(pool-\d+-thread-\d+) iniciando", o))
    if len(threads) > 3: f.append(f"mais de 3 threads simultâneas no pool: {sorted(threads)}")
    if "Todas as tarefas foram concluídas." not in o: f.append("falta a mensagem final")
    return f

def v13(o):
    linhas_ord = re.findall(r"^\[(\d+(?:, \d+)*)\]$", o, re.M)
    matriz = [[int(x) for x in l.split(", ")] for l in linhas_ord]
    f = []
    if len(matriz) != 4: return ["esperava a matriz final com 4 linhas"]
    for i, l in enumerate(matriz):
        if l != sorted(l): f.append(f"linha {i} não está ordenada: {l}")
    # mesma matriz de entrada do exercício
    if sorted(sum(matriz, [])) != sorted([5, 3, 8, 1, 9, 2, 7, 4, 6, 0, 3, 8, 1, 5, 2, 9]) and not f:
        f.append("os elementos da matriz ordenada não conferem com a entrada")
    return f

def v14(o):
    m = re.findall(r"^\[(\d+(?:, \d+)*)\]$", o, re.M)
    esperado = ["1, 2, 3, 4", "5, 6, 7, 8", "9, 10, 11, 12", "13, 14, 15, 16"]
    return [] if m == esperado else [f"matriz resultado inesperada: {m}"]

def v15(o):
    return [] if "454396537" in o else ["soma dos primos até 100000 != 454396537"]

def v16(o):
    f = []
    if contar(o, "iniciando rastreamento") != 5: f.append("esperava 5 inícios")
    if contar(o, "concluiu o rastreamento") != 5: f.append("esperava 5 conclusões")
    if "Rastreamento concluído para todos os sites." not in o: f.append("falta a mensagem final")
    return f

def v17(o):
    f = []
    if "Saldo final: 750.0" not in o: f.append("saldo final != 750.0 (1000 + 5x100 - 5x150)")
    saldos = [float(s) for s in re.findall(r"Saldo atual: (-?\d+\.\d+)", o)]
    if any(s < 0 for s in saldos): f.append("saldo negativo durante a execução")
    return f


VERIFICACOES = {
    1: v01, 2: v02, 3: v03, 4: v04, 5: v05, 6: v06, 7: v07, 8: v08, 9: v09, 10: v10,
    11: v11, 12: v12, 13: v13, 14: v14, 15: v15, 16: v16, 17: v17,
}


def compilar(arquivos, destino):
    r = subprocess.run(["javac", "-encoding", "UTF-8", "-Xlint:none", "-d", destino] + arquivos,
                       capture_output=True, text=True, env=ENV)
    saida = "\n".join(l for l in r.stderr.splitlines() if not l.startswith("Picked up"))
    return r.returncode == 0, saida


def classe_principal(arquivo):
    """Devolve a última classe de TOPO (declarada na coluna 0) anterior ao 'static void main'."""
    src = open(arquivo, encoding="utf-8").read()
    pos = src.find("static void main")
    if pos < 0:
        return None
    nomes = re.findall(r"(?m)^(?:public\s+)?(?:final\s+)?class\s+(\w+)", src[:pos])
    return nomes[-1] if nomes else None


def executar(classe, diretorio, limite=90):
    r = subprocess.run(["java"] + JOPT + ["-cp", diretorio, classe], capture_output=True, text=True,
                       env=ENV, timeout=limite)
    saida = "\n".join(l for l in (r.stdout + r.stderr).splitlines() if not l.startswith("Picked up"))
    return r.returncode, saida


def main():
    falhas = 0
    total = 0
    tmp = tempfile.mkdtemp(prefix="poo2_threads_")
    try:
        if FAZ_EXERCICIOS:
            print("== Mão na Massa 6: 17 exercícios ==")
        for n in (range(1, 18) if FAZ_EXERCICIOS else []):
            total += 1
            arq = os.path.join(EXERCICIOS, f"Exercicio{n:02d}.java")
            dest = os.path.join(tmp, f"ex{n:02d}")
            os.makedirs(dest)
            ok, erro = compilar([arq], dest)
            if not ok:
                falhas += 1
                print(f"FALHA Exercício {n:02d}: não compila\n      | " + erro.replace("\n", "\n      | "))
                continue
            classe = classe_principal(arq)
            if not classe:
                falhas += 1
                print(f"FALHA Exercício {n:02d}: classe com main não encontrada")
                continue
            try:
                rc, saida = executar(classe, dest)
            except subprocess.TimeoutExpired:
                falhas += 1
                print(f"FALHA Exercício {n:02d}: excedeu o tempo limite (possível deadlock)")
                continue
            problemas = VERIFICACOES[n](saida)
            if rc != 0:
                problemas.append(f"código de saída {rc}")
            if problemas:
                falhas += 1
            print(("OK    " if not problemas else "FALHA ") + f"Exercício {n:02d} ({classe})"
                  + ("" if not problemas else " -> " + "; ".join(problemas)))
            if VERBOSE or problemas:
                print("      | " + saida.replace("\n", "\n      | ")[:1500])

        if FAZ_EXEMPLOS:
            print("== Exemplos da aula (compilação e execução) ==")
            fontes = sorted(glob.glob(os.path.join(EXEMPLOS, "*.java")))
            dest = os.path.join(tmp, "exemplos")
            os.makedirs(dest)
            total += 1
            ok, erro = compilar(fontes, dest)
            print(("OK    " if ok else "FALHA ") + f"compilação dos {len(fontes)} arquivos .java")
            if not ok:
                falhas += 1
                print("      | " + erro.replace("\n", "\n      | "))
        if FAZ_EXEMPLOS and ok:
            casos = {
                "ExemploThread": ["Main finalizada.", "Thread 1 - Contador: 5", "Thread 2 - Contador: 5"],
                "SistemaPedidos": ["Todos os pedidos foram enviados para processamento."]
                                  + [f"Pedido {1000 + i} processado com sucesso." for i in range(1, 11)],
                "SistemaPedidosLambda": [f"finalizou pedido {1000 + i}" for i in range(1, 6)],
            }
            for classe, trechos in casos.items():
                total += 1
                try:
                    rc, saida = executar(classe, dest)
                except subprocess.TimeoutExpired:
                    falhas += 1
                    print(f"FALHA {classe}: excedeu o tempo limite")
                    continue
                faltam = [t for t in trechos if t not in saida]
                if rc != 0:
                    faltam.append(f"código de saída {rc}")
                if faltam:
                    falhas += 1
                print(("OK    " if not faltam else "FALHA ") + classe + ("" if not faltam else f" -> {faltam}"))
                if VERBOSE or faltam:
                    print("      | " + saida.replace("\n", "\n      | ")[:1500])
    finally:
        shutil.rmtree(tmp, ignore_errors=True)

    print(f"\nverificações: {total}  falhas: {falhas}")
    return 1 if falhas else 0


if __name__ == "__main__":
    sys.exit(main())
