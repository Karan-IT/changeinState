package org.state.test;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.TestNG;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

import static io.restassured.RestAssured.given;

public class stateTest {
    private static final String EMAIL = "trilok.sharma@hostbooks.com";
    private static final String PASSWORD = "HHbtax1234";
    private static final String LOGIN_URL = "https://payrollapi.hostbooks.in/payroll/login";

    // Tenant details (replace with your actual tenant IDs and license keys)
    private static final String[] TENANT_IDS = {
            "70f333aa-8a74-4cc9-868a-ef6e874cace6",
            "788b249e-331c-42af-af2b-e31be97839c4"
            // add rest here...
    };

    private static final String[] LICENSE_KEYS = {
            "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJ0cmlsb2suc2hhcm1hQGhvc3Rib29rcy5jb20iLCJpYXQiOjE3NTM3NDcyMDAsImV4cCI6MTc4NTI4MzIwMCwidG9rZW5fdHlwZSI6ImxpY2Vuc2UiLCJzdWJzY3JpcHRpb24iOiJwcmVtaXVtIn0.cZk380TRW3m5T-9BpueN3-55jNmHJvEfE71pGtpz6gbdyivJgsz-QkgDsfnByHkrCG5rQ7DVzcEfgXJ_P7Gifw",
            "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJ0cmlsb2suc2hhcm1hQGhvc3Rib29rcy5jb20iLCJpYXQiOjE3NTM3NDcyMDAsImV4cCI6MTc4NTI4MzIwMCwidG9rZW5fdHlwZSI6ImxpY2Vuc2UiLCJzdWJzY3JpcHRpb24iOiJwcmVtaXVtIn0.cZk380TRW3m5T-9BpueN3-55jNmHJvEfE71pGtpz6gbdyivJgsz-QkgDsfnByHkrCG5rQ7DVzcEfgXJ_P7Gifw"
            // add rest here...
    };

    @Test
    public void simulateTenantsSequentially() {
        for (int i = 0; i < TENANT_IDS.length; i++) {
            String tenantId = TENANT_IDS[i];
            String licenseKey = LICENSE_KEYS[i];

            System.out.println("\n=== Tenant " + (i + 1) + " (" + tenantId + ") ===");

            // Login and get Bearer Token for this tenant
            String bearerToken = loginAndGetBearerToken(licenseKey);
            System.out.println("Bearer Token for tenant " + tenantId + ": " + bearerToken);

            //Simulate activity (call frontend/init API 2-3 times)
            for (int j = 1; j <= 3; j++) {
                Response response = given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("x-license-key", licenseKey)
                        .header("x-tenant", tenantId)
                        .get("https://payrollapi.hostbooks.in/frontend/init?dbUuid=" + tenantId)
                        .andReturn();

                System.out.println("Call " + j + " → Status: " + response.getStatusCode());

                // Optional: print tenant name from response if available
                String tenantName = response.jsonPath().getString("tenant.name");
                System.out.println("Tenant Name from response: " + tenantName);
            }
        }
    }

    private String loginAndGetBearerToken(String licenseKey) {
        RestAssured.useRelaxedHTTPSValidation();

        Response response = given()
                .header("x-license-key", licenseKey)
                .header("Content-Type", "application/json")
                .body("{\"email\":\"" + EMAIL + "\",\"password\":\"" + PASSWORD + "\"}")
                .post(LOGIN_URL)
                .andReturn();

        System.out.println("Login Response: " + response.getBody().asString());

        if (response.getStatusCode() == 200) {
            // Extract token from correct JSON path
            return response.jsonPath().getString("data.auth.authToken");
        } else {
            throw new RuntimeException("Login failed! Status: " + response.getStatusCode());
        }
    }
}
