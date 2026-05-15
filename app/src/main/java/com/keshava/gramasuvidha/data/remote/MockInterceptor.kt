package com.keshava.gramasuvidha.data.remote

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

class MockInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val uri = chain.request().url.toUri().toString()
        
        val responseString = when {
            uri.endsWith("projects") -> getMockProjects()
            uri.contains("project/") -> getMockProjectDetail()
            uri.endsWith("ratings") -> "{}"
            uri.endsWith("complaints") -> "{}"
            uri.endsWith("notifications") -> "[]"
            else -> "[]"
        }

        return Response.Builder()
            .code(200)
            .message("OK")
            .request(chain.request())
            .protocol(Protocol.HTTP_1_1)
            .body(responseString.toByteArray().toResponseBody("application/json".toMediaTypeOrNull()))
            .addHeader("content-type", "application/json")
            .build()
    }

    private fun getMockProjects(): String {
        return """
            [
              {
                "id": "P001",
                "name": "Road Repair - Main Street",
                "nameKn": "ಮುಖ್ಯ ರಸ್ತೆ ದುರಸ್ತಿ",
                "category": "Roads",
                "progressPercent": 65,
                "status": "ONGOING",
                "budget": "₹5,00,000",
                "spentBudget": "₹3,25,000",
                "location": "Gram Panchayat Ward 3",
                "contractorId": "V001",
                "startDate": "2024-01-15",
                "expectedCompletion": "2024-03-30",
                "description": "Asphalting and drainage repair",
                "imageUrl": "https://picsum.photos/400/200?random=1",
                "beforeImages": ["https://picsum.photos/300/200?random=2"],
                "afterImages": [],
                "ratings": [],
                "latitude": 12.9172,
                "longitude": 77.4837
              },
              {
                "id": "P002",
                "name": "Borewell Installation",
                "nameKn": "ಬೋರ್ವೆಲ್ ಅಳವಡಿಕೆ",
                "category": "Water",
                "progressPercent": 100,
                "status": "COMPLETED",
                "budget": "₹2,50,000",
                "spentBudget": "₹2,50,000",
                "location": "Ward 5, Near Temple",
                "contractorId": "V002",
                "startDate": "2023-11-01",
                "expectedCompletion": "2023-12-15",
                "description": "New borewell for drinking water supply",
                "imageUrl": "https://picsum.photos/400/200?random=3",
                "beforeImages": ["https://picsum.photos/300/200?random=4"],
                "afterImages": ["https://picsum.photos/300/200?random=5"],
                "ratings": [],
                "latitude": 12.9806,
                "longitude": 77.5512
              },
              {
                "id": "P003",
                "name": "Primary School Renovation",
                "nameKn": "ಪ್ರಾಥಮಿಕ ಶಾಲೆಯ ನವೀಕರಣ",
                "category": "Schools",
                "progressPercent": 25,
                "status": "DELAYED",
                "budget": "₹15,00,000",
                "spentBudget": "₹4,00,000",
                "location": "Gram Panchayat Center",
                "contractorId": "V003",
                "startDate": "2024-02-01",
                "expectedCompletion": "2024-06-30",
                "description": "Painting, roof repair, and new benches",
                "imageUrl": "https://picsum.photos/400/200?random=6",
                "beforeImages": ["https://picsum.photos/300/200?random=7"],
                "afterImages": [],
                "ratings": [],
                "latitude": 12.9698,
                "longitude": 77.7500
              }
            ]
        """.trimIndent()
    }

    private fun getMockProjectDetail(): String {
        return """
            {
              "id": "P001",
              "name": "Road Repair - Main Street",
              "nameKn": "ಮುಖ್ಯ ರಸ್ತೆ ದುರಸ್ತಿ",
              "category": "Roads",
              "progressPercent": 65,
              "status": "ONGOING",
              "budget": "₹5,00,000",
              "spentBudget": "₹3,25,000",
              "location": "Gram Panchayat Ward 3",
              "contractorId": "V001",
              "startDate": "2024-01-15",
              "expectedCompletion": "2024-03-30",
              "description": "Asphalting and drainage repair",
              "imageUrl": "https://picsum.photos/400/200?random=1",
              "beforeImages": ["https://picsum.photos/300/200?random=2", "https://picsum.photos/300/200?random=8"],
              "afterImages": [],
              "ratings": [],
              "latitude": 12.9172,
              "longitude": 77.4837
            }
        """.trimIndent()
    }
}
