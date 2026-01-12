
@Test
public void testWithJsonTestCases() throws Exception {
    ObjectMapper mapper = new ObjectMapper();
    
    try (InputStream input = getClass().getResourceAsStream("/test_cases.json")) {
        if (input == null) {
            fail("test_cases.json not found in test resources");
            return;
        }
        
        Map<String, Object>[] testCases = mapper.readValue(input, Map[].class);
        int passed = 0;
        
        for (Map<String, Object> tc : testCases) {
            String name = (String) tc.getOrDefault("name", "Unnamed Test");
            int n = (int) tc.getOrDefault("n", 8);
            int d = (int) tc.getOrDefault("d", 5);
            double p1 = ((Number) tc.getOrDefault("p1", 0.5)).doubleValue();
            double p2 = ((Number) tc.getOrDefault("p2", 0.3)).doubleValue();
            
            try {
                boolean result = runAndVerifySynchBT(n, d, p1, p2);
                assertTrue("Test case failed: " + name, result);
                passed++;
                System.out.println("✓ " + name + " - PASSED");
            } catch (AssertionError e) {
                System.out.println("✗ " + name + " - FAILED: " + e.getMessage());
                continue;
            }
        }
        
        System.out.println("\nTest Summary: " + passed + "/" + testCases.length + " passed");
        assertEquals("All test cases should pass", testCases.length, passed);
}