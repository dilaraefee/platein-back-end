from flask import Flask, request, jsonify
from transformers import pipeline
from PIL import Image
import io

app = Flask(__name__)

pipe = pipeline("image-classification", model="Jacques7103/Food-Recognition")

@app.route('/classify', methods=['POST'])
def classify_image():
    print("Classify route accessed.") 

    file = request.files['image']
    if file:
        print("File received.")
        
        image = Image.open(io.BytesIO(file.read()))
        result = pipe(image)
        food_name = result[0]['label']
        
        print(f"Food classified as: {food_name}")
        
        return jsonify({"food_name": food_name})
    else:
        print("No file provided.")
        return jsonify({"error": "No file provided"}), 400

if __name__ == '__main__':
    app.run(debug=False, host="0.0.0.0", port=8000)

