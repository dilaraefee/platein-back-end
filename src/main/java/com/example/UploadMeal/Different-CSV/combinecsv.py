import os
import pandas as pd
from sqlalchemy import create_engine, text

# CSV'yi oku
base_dir = os.path.dirname(os.path.abspath(__file__))
csv_path = os.path.join(base_dir, "Food101_Nutrients_with_images.csv")
df = pd.read_csv(csv_path)

# MySQL bağlantısı
user = "root"
password = "password"
host = "localhost"
database = "tabaq"
engine = create_engine(f"mysql+pymysql://{user}:{password}@{host}/{database}")

# id ile meal_name ve default_image kolonlarını güncelle
with engine.begin() as connection:
    for i, row in df.iterrows():
        record_id = i + 1  # id veritabanında 1’den başlıyorsa
        meal_name = row['meal_name']
        default_image = row['default_image']
        
        query = text("""
            UPDATE meal
            SET meal_name = :meal_name,
                default_image = :default_image
            WHERE mealid = :record_id
        """)
        
        connection.execute(query, {
            "meal_name": meal_name,
            "default_image": default_image,
            "record_id": record_id
        })

print("Veritabanındaki meal_name ve default_image kolonları ID üzerinden başarıyla güncellendi.")
