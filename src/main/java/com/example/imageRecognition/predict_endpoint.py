from flask import Flask, request, jsonify
import torch
from torchvision import transforms
from PIL import Image
import timm
import numpy as np
import joblib
import os

app = Flask(__name__)
print("Current working directory:", os.getcwd())

# ViT model yükleniyor (sadece inference için CPU yeterli)
model = timm.create_model("vit_base_patch16_224", pretrained=True)
model.eval()

# Görüntü ön işleme
transform = transforms.Compose([
    transforms.Resize((224, 224)),
    transforms.ToTensor(),
    transforms.Normalize(mean=[0.5]*3, std=[0.5]*3)
])

base_dir = os.path.dirname(os.path.abspath(__file__))
clf = joblib.load(os.path.join(base_dir, "model", "linear_svc_model.pkl"))
fs = joblib.load(os.path.join(base_dir, "model", "feature_selector.pkl"))

@app.route("/classify", methods=["POST"])
def classify():
    if 'image' not in request.files:
        print("Error: No image provided") 
        return jsonify({"error": "No image provided"}), 400

    image = Image.open(request.files['image']).convert("RGB")
    image_tensor = transform(image).unsqueeze(0)

    with torch.no_grad():
        features = model.forward_features(image_tensor)
        cls_token = features[:, 0, :].numpy()

    selected_features = fs.transform(cls_token)
    prediction = clf.predict(selected_features)

    print(f"Prediction: {prediction[0]}")  # Tahmin sonucu konsola yazdır

    return jsonify({"prediction": int(prediction[0])})

if __name__ == "__main__":
    print("Flask application is starting...")  # Uygulama başlatıldığında konsola yazdır
    app.run(debug=False, host="0.0.0.0", port=8000)
