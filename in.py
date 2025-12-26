from sqlalchemy import create_engine,text
import sys,os
import pandas as pd
import mysql.connector
from mysql.connector import Error
import time


USER = "codetest"
PWD = "swordfish"
HOST = "localhost"
PORT = "3306"
DBNAME = "codetest"

db_url = f"mysql+mysqlconnector://{USER}:{PWD}@{HOST}:{PORT}/{DBNAME}"

config = {
    "host": HOST,
    "user": USER,
    "password": PWD,
    "database": DBNAME
}


engine = create_engine(db_url, echo=False)

tables = ['DIM_HOA','DIM_LO_INFO','DIM_MARKET_INFO','DIM_PROPERTY_INFO','DIM_REHAB','FACTS']
tables_col = {}

def mapping(json,col):
    


for i in tables:
    query = text(f"SHOW COLUMNS FROM {i}")
    colunas = pd.read_sql_query(sql=query, con=engine)
    tables_col |= {i : colunas['Field']}

    i = pd.DataFrame(columns=list(colunas['Field']))



#print(tables_col)


