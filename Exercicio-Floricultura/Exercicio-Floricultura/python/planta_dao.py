# planta_dao.py

from mysql.connector import Error

from connection_dao import close_connection, get_connection


# Questão 1
def inserir_planta(nome, especie, preco, estoque):
    conn = get_connection()
    if conn is None:
        return None
    cursor = conn.cursor()
    sql = "INSERT INTO planta (nome, especie, preco, estoque) VALUES (%s, %s, %s, %s)"
    try:
        cursor.execute(sql, (nome, especie, preco, estoque))
        conn.commit()
        return cursor.lastrowid
    except Error as e:
        print(f"Erro ao inserir: {e}")
        conn.rollback()
        return None
    finally:
        close_connection(conn, cursor)


# Questão 2
def listar_plantas():
    conn = get_connection()
    if conn is None:
        return []
    cursor = conn.cursor()
    sql = "SELECT id, nome, especie, preco, estoque FROM planta ORDER BY id"
    try:
        cursor.execute(sql)
        return cursor.fetchall()
    except Error as e:
        print(f"Erro ao listar: {e}")
        return []
    finally:
        close_connection(conn, cursor)


# Questão 3
def buscar_por_especie(especie):
    conn = get_connection()
    if conn is None:
        return []
    cursor = conn.cursor()
    sql = "SELECT id, nome, especie, preco, estoque FROM planta WHERE especie = %s ORDER BY id"
    try:
        cursor.execute(sql, (especie,))
        return cursor.fetchall()
    except Error as e:
        print(f"Erro ao buscar: {e}")
        return []
    finally:
        close_connection(conn, cursor)


# Questão 4
def atualizar_preco(id_planta, novo_preco):
    conn = get_connection()
    if conn is None:
        return False
    cursor = conn.cursor()
    sql = "UPDATE planta SET preco = %s WHERE id = %s"
    try:
        cursor.execute(sql, (novo_preco, id_planta))
        conn.commit()
        return cursor.rowcount > 0
    except Error as e:
        print(f"Erro ao atualizar: {e}")
        conn.rollback()
        return False
    finally:
        close_connection(conn, cursor)


# Questão 5
def remover_planta(id_planta):
    conn = get_connection()
    if conn is None:
        return False
    cursor = conn.cursor()
    sql = "DELETE FROM planta WHERE id = %s"
    try:
        cursor.execute(sql, (id_planta,))
        conn.commit()
        return cursor.rowcount > 0
    except Error as e:
        print(f"Erro ao remover: {e}")
        conn.rollback()
        return False
    finally:
        close_connection(conn, cursor)


# Questão 6
def valor_total_estoque():
    conn = get_connection()
    if conn is None:
        return 0.0
    cursor = conn.cursor()
    sql = "SELECT COALESCE(SUM(preco * estoque), 0) FROM planta"
    try:
        cursor.execute(sql)
        total = cursor.fetchone()[0]
        return float(total)
    except Error as e:
        print(f"Erro ao calcular total: {e}")
        return 0.0
    finally:
        close_connection(conn, cursor)
