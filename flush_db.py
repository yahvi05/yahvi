import psycopg2
import sys

try:
    conn = psycopg2.connect(
        dbname="xeno_crm",
        user="postgres",
        password="root",
        host="localhost",
        port="5432"
    )
    conn.autocommit = True
    cur = conn.cursor()

    # Get all tables in the public schema
    cur.execute("""
        SELECT table_name 
        FROM information_schema.tables 
        WHERE table_schema = 'public' 
          AND table_type = 'BASE TABLE';
    """)
    tables = cur.fetchall()

    if tables:
        table_names = [f'"{t[0]}"' for t in tables]
        truncate_query = f"TRUNCATE TABLE {', '.join(table_names)} CASCADE;"
        print("Executing:", truncate_query)
        cur.execute(truncate_query)
        print("Database flushed successfully. All data removed.")
    else:
        print("No tables found in the database to flush.")

    cur.close()
    conn.close()

except Exception as e:
    print(f"Error flushing database: {e}")
    sys.exit(1)
