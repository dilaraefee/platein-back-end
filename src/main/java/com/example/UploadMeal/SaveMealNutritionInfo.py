import os
import pandas as pd
from sqlalchemy import create_engine
import base64

base_dir = os.path.dirname(os.path.abspath(__file__))
csv_path = os.path.join(base_dir, "Food101_Nutrients_with_images.csv")

df = pd.read_csv(csv_path)

df.columns = [col.strip().lower().replace(' ', '_') for col in df.columns]
df.rename(columns={'food': 'meal_name'}, inplace=True)

def base64_to_bytes(s):
    try:
        return base64.b64decode(s)
    except Exception:
        return None

df['default_image'] = df['default_image'].apply(lambda x: base64_to_bytes(x) if pd.notnull(x) else None)

user = "root"
password = "password"
host = "localhost"
database = "tabaq"

engine = create_engine(f"mysql+pymysql://{user}:{password}@{host}/{database}")

df.to_sql(name='meal', con=engine, if_exists='append', index=False)

print("CSV data successfully imported into MySQL!")
