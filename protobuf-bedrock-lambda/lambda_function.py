import base64
import json
import logging
import boto3
import message_pb2

# Initialize logger
logger = logging.getLogger()
logger.setLevel(logging.INFO)

# Initialize the Bedrock client
bedrock_client = boto3.client('bedrock-runtime', region_name='us-east-1')  # Update to your region

# Hardcoded details for the Bedrock model
MODEL_ID = "cohere.command-r-plus-v1:0"  # Replace with your Bedrock model ID
CONTENT_TYPE = "application/json"
ACCEPT = "*/*"

def lambda_handler(event, context):
    """
    Lambda function to handle Protobuf requests and query a Bedrock model.

    Args:
    - event (dict): The payload containing the request data.
    - context: AWS Lambda context object.

    Returns:
    - dict: Protobuf-encoded response from Bedrock model or error message.
    """
    logger.info("Lambda function started")
    logger.info(f"Received event: {json.dumps(event)}")

    try:
        # Check if the request is base64-encoded
        is_base64_encoded = event.get('isBase64Encoded', False)
        body = event.get('body', '')

        if not body:
            logger.error("Missing 'body' in the input event")
            return {
                "statusCode": 400,
                "body": json.dumps({"error": "Missing 'body' in the input event."})
            }

        if is_base64_encoded:
            # Decode the base64-encoded body
            body_bytes = base64.b64decode(body)
        else:
            # Assume the body is binary data
            body_bytes = bytes(body, encoding='utf-8')

        # Deserialize the GenerateRequest message
        generate_request = message_pb2.GenerateRequest()
        generate_request.ParseFromString(body_bytes)

        query = generate_request.query
        logger.info(f"Extracted query from Protobuf: {query}")

        # Generate response using Amazon Bedrock
        generated_text = generate_text_with_bedrock(query)

        # Create GenerateResponse message
        generate_response = message_pb2.GenerateResponse(response=generated_text)

        # Serialize the response
        response_bytes = generate_response.SerializeToString()

        # Base64-encode the response
        response_base64 = base64.b64encode(response_bytes).decode('utf-8')

        return {
            'statusCode': 200,
            'headers': {
                'Content-Type': 'application/octet-stream'
            },
            'body': response_base64,
            'isBase64Encoded': True
        }

    except Exception as e:
        logger.error(f"Error occurred: {str(e)}", exc_info=True)
        return {
            "statusCode": 500,
            "body": json.dumps({"error": str(e)})
        }


def generate_text_with_bedrock(query):
    """
    Query the Bedrock model with the provided input and return the generated text.

    Args:
    - query (str): The input query string.

    Returns:
    - str: The generated response text.
    """
    try:
        logger.info(f"Preparing request for Bedrock with query: {query}")

        # Construct the request body
        request_body = {
            "chat_history": [
                {"role": "USER", "message": "What is an interesting new role in AI if I don't have an ML background"},
                {"role": "CHATBOT", "message": "You could explore being a prompt engineer!"}
            ],
            "message": query
        }

        logger.info(f"Constructed request body: {json.dumps(request_body)}")

        # Invoke the Bedrock model
        logger.info(f"Invoking Bedrock model with ID: {MODEL_ID}")
        response = bedrock_client.invoke_model(
            modelId=MODEL_ID,
            contentType=CONTENT_TYPE,
            accept=ACCEPT,
            body=json.dumps(request_body)
        )

        # Parse the response
        response_body = response['body'].read().decode('utf-8')
        logger.info("Bedrock model invocation succeeded")
        logger.debug(f"Raw response: {response_body}")

        return response_body

    except Exception as e:
        logger.error(f"Error occurred during Bedrock model invocation: {str(e)}", exc_info=True)
        raise