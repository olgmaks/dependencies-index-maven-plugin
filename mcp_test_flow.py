import subprocess
import json
import sys
import time

def send_request(proc, request):
    line = json.dumps(request) + "\n"
    print(f"SENDING: {line.strip()}")
    proc.stdin.write(line)
    proc.stdin.flush()

def read_response(proc):
    line = proc.stdout.readline()
    if not line:
        return None
    print(f"RECEIVED: {line.strip()}")
    return json.loads(line)

def get_response(proc, req_id):
    while True:
        response = read_response(proc)
        if not response:
            return None
        if response.get("id") == req_id:
            return response
        if "method" in response:
            print(f"Skipping notification: {response['method']}")
        else:
            print(f"Skipping unknown message: {response}")

def main():
    cmd = ["java", "-jar", "./target/depindex-maven-plugin-1.0.jar"]
    
    print(f"Starting MCP server with command: {' '.join(cmd)}")
    proc = subprocess.Popen(
        cmd,
        stdin=subprocess.PIPE,
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        text=True,
        bufsize=1
    )

    try:
        # 1. Initialize
        init_request = {
            "jsonrpc": "2.0",
            "id": 1,
            "method": "initialize",
            "params": {
                "protocolVersion": "2024-11-05",
                "capabilities": {},
                "clientInfo": {
                    "name": "test-client",
                    "version": "1.0.0"
                }
            }
        }
        send_request(proc, init_request)
        
        response = get_response(proc, 1)
        if response:
            print("Initialization response received.")
            
            # Send initialized notification
            initialized_notification = {
                "jsonrpc": "2.0",
                "method": "notifications/initialized"
            }
            send_request(proc, initialized_notification)
        else:
            print("Failed to get initialization response.")
            return

        # 2. Tools List
        list_request = {
            "jsonrpc": "2.0",
            "id": 2,
            "method": "tools/list",
            "params": {}
        }
        send_request(proc, list_request)
        
        response = get_response(proc, 2)
        if response and "result" in response:
            tools = response.get("result", {}).get("tools", [])
            print(f"Found {len(tools)} tools.")
            for tool in tools:
                print(f" - {tool['name']}: {tool['description']}")
        else:
            print("Failed to get tools list.")
                
        # 4. Call maven_test
        test_request = {
            "jsonrpc": "2.0",
            "id": 4,
            "method": "tools/call",
            "params": {
                "name": "maven_test",
                "arguments": {
                    "properties": {
                        "skipTests": "false"
                    }
                }
            }
        }
        send_request(proc, test_request)
        
        response = get_response(proc, 4)
        if response and "result" in response:
            print("Maven test completed.")
        else:
            print("Maven test failed.")

        # 4b. Call maven_test_single
        test_single_request = {
            "jsonrpc": "2.0",
            "id": "4b",
            "method": "tools/call",
            "params": {
                "name": "maven_test_single",
                "arguments": {
                    "test": "SomeTest#testSomething"
                }
            }
        }
        send_request(proc, test_single_request)
        
        response = get_response(proc, "4b")
        if response and "result" in response:
            print("Maven test_single completed.")
            content = response["result"]["content"][0]["text"]
            if "BUILD SUCCESS" in content and "Hello World" in content:
                print("SUCCESS: maven_test_single matched expected output!")
            else:
                print("FAILURE: maven_test_single did not yield expected output.")
        else:
            print("Maven test_single failed.")

        # 5. Call maven_dependency_tree
        deptree_request = {
            "jsonrpc": "2.0",
            "id": 5,
            "method": "tools/call",
            "params": {
                "name": "maven_dependency_tree",
                "arguments": {}
            }
        }
        send_request(proc, deptree_request)
        
        response = get_response(proc, 5)
        if response and "result" in response:
            print("Maven dependency tree completed.")
        else:
            print("Maven dependency tree failed.")

        # 6. Call maven_compile in secrets-keeper-app
        compile_request = {
            "jsonrpc": "2.0",
            "id": 6,
            "method": "tools/call",
            "params": {
                "name": "maven_compile",
                "arguments": {
                    "projectPath": "/Users/olegue/Programming/java/secrets-keeper-app"
                }
            }
        }
        send_request(proc, compile_request)
        
        response = get_response(proc, 6)
        if response and "result" in response:
            print("Maven compile completed (secrets-keeper-app).")
        else:
            print("Maven compile failed.")

        # 7. Call maven_compile in /tmp/test-project (should fail with errors)
        error_compile_request = {
            "jsonrpc": "2.0",
            "id": 7,
            "method": "tools/call",
            "params": {
                "name": "maven_compile",
                "arguments": {
                    "projectPath": "/tmp/test-project"
                }
            }
        }
        send_request(proc, error_compile_request)
        
        response = get_response(proc, 7)
        if response and "result" in response:
            content = response["result"]["content"][0]["text"]
            print("Maven compile result for test-project received.")
            if ("[ERROR]" in content or "[SYSTEM ERROR]" in content) and "BUILD FAILED" in content:
                print("SUCCESS: Compile errors were correctly captured and reported!")
                print(f"Captured errors snippet: {content[:200]}...")
            else:
                print("FAILURE: Compile errors were NOT found in output or build didn't fail as expected.")
                print(f"Full output: {content}")
        else:
            print("Failed to get response for error compile test.")

    except Exception as e:
        print(f"Error: {e}")
    finally:
        print("Closing server...")
        proc.terminate()
        try:
            stdout, stderr = proc.communicate(timeout=5)
            if stderr:
                print(f"Server stderr:\n{stderr}")
        except subprocess.TimeoutExpired:
            proc.kill()
            stdout, stderr = proc.communicate()
            if stderr:
                print(f"Server stderr:\n{stderr}")

if __name__ == "__main__":
    main()
