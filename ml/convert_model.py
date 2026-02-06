#!/usr/bin/env python3
"""
Convert Keras .h5 model to TensorFlow SavedModel format for Java integration
"""

import os
import sys
import tensorflow as tf
import numpy as np

def custom_depthwise_conv2d(config):
    """Custom object handler for DepthwiseConv2D compatibility"""
    # Remove the 'groups' parameter if present
    if 'groups' in config:
        del config['groups']
    return tf.keras.layers.DepthwiseConv2D.from_config(config)

def convert_h5_to_savedmodel(h5_path, savedmodel_path):
    """
    Convert a Keras .h5 model to TensorFlow SavedModel format
    
    Args:
        h5_path: Path to the .h5 model file
        savedmodel_path: Path where the SavedModel will be saved
    """
    print(f"Loading model from: {h5_path}")
    
    # Load the Keras model with custom objects for compatibility
    custom_objects = {
        'DepthwiseConv2D': custom_depthwise_conv2d
    }
    
    try:
        model = tf.keras.models.load_model(h5_path, custom_objects=custom_objects)
    except Exception as e:
        print(f"Error loading with custom objects: {e}")
        print("Attempting to load with compile=False...")
        model = tf.keras.models.load_model(h5_path, compile=False)
    
    # Print model summary for verification
    print("\nModel Summary:")
    model.summary()
    
    # Get input/output information
    print("\nModel Input Shape:", model.input_shape)
    print("Model Output Shape:", model.output_shape)
    
    # Save as SavedModel format
    print(f"\nConverting to SavedModel format at: {savedmodel_path}")
    tf.saved_model.save(model, savedmodel_path)
    
    # Also save using the model.save method for additional compatibility
    # model.save(savedmodel_path, save_format='tf')
    
    print("\nConversion completed successfully!")
    
    # Print signature information for Java integration
    print("\n=== Important Information for Java Integration ===")
    print("Input tensor name: serving_default_input_layer")
    print("Output tensor name: StatefulPartitionedCall")
    print("Expected input shape: (batch_size, 224, 224, 3)")
    print("Output shape: (batch_size, 15)")
    
    # Verify the saved model
    print("\nVerifying saved model...")
    loaded_model = tf.saved_model.load(savedmodel_path)
    print("Model loaded successfully!")
    
    # Print available signatures
    print("\nAvailable signatures:")
    for signature_key in loaded_model.signatures.keys():
        print(f"  - {signature_key}")
        signature = loaded_model.signatures[signature_key]
        print(f"    Inputs: {signature.inputs}")
        print(f"    Outputs: {signature.outputs}")
    
    return True

def test_savedmodel(savedmodel_path):
    """
    Test the converted SavedModel with a dummy input
    """
    print("\n=== Testing SavedModel ===")
    
    # Load the saved model
    model = tf.saved_model.load(savedmodel_path)
    infer = model.signatures['serving_default']
    
    # Create a dummy input (batch_size=1, 224x224x3)
    dummy_input = tf.constant(np.random.random((1, 224, 224, 3)).astype(np.float32))
    
    # Run inference
    predictions = infer(dummy_input)
    
    # Get the output tensor (usually the first output)
    output_key = list(predictions.keys())[0]
    output = predictions[output_key]
    
    print(f"Test input shape: {dummy_input.shape}")
    print(f"Test output shape: {output.shape}")
    print(f"Output tensor key: {output_key}")
    print(f"Sample predictions (first 5 classes): {output.numpy()[0][:5]}")
    
    # Define class names for chest X-ray pathologies
    class_names = [
        "Atelectasis", "Cardiomegaly", "Effusion", "Infiltration", 
        "Mass", "Nodule", "Pneumonia", "Pneumothorax", "Consolidation", 
        "Edema", "Emphysema", "Fibrosis", "Pleural_Thickening", 
        "Hernia", "No Finding"
    ]
    
    print("\nClass probabilities:")
    for i, (name, prob) in enumerate(zip(class_names, output.numpy()[0])):
        print(f"  {name}: {prob:.4f}")
    
    return True

def main():
    # Paths
    h5_model_path = "../../cnn_model.h5"  # Relative to ml directory
    savedmodel_path = "./chest_xray_model"
    
    # Check if h5 file exists
    if not os.path.exists(h5_model_path):
        print(f"Error: Model file not found at {h5_model_path}")
        print(f"Current directory: {os.getcwd()}")
        sys.exit(1)
    
    # Convert the model
    success = convert_h5_to_savedmodel(h5_model_path, savedmodel_path)
    
    if success:
        # Test the converted model
        test_savedmodel(savedmodel_path)
        
        print("\n=== Conversion Complete ===")
        print(f"SavedModel created at: {os.path.abspath(savedmodel_path)}")
        print("\nTo use in Java:")
        print("  1. Copy the 'chest_xray_model' directory to your Java project")
        print("  2. Use SavedModelBundle.load(modelPath, \"serve\") to load the model")
        print("  3. Use the input/output tensor names shown above for inference")

if __name__ == "__main__":
    main()