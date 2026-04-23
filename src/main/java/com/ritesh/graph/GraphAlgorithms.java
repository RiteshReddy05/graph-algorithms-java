package com.ritesh.graph;

import java.util.*;

public class GraphAlgorithms {
    private int vertices;
    private List<List<int[]>> adjList;

    public GraphAlgorithms(int vertices) {
        this.vertices = vertices;
        adjList = new ArrayList<>();
        for (int i = 0; i < vertices; i++) adjList.add(new ArrayList<>());
    }

    public void addEdge(int u, int v, int weight) {
        adjList.get(u).add(new int[]{v, weight});
        adjList.get(v).add(new int[]{u, weight});
    }

    public void addDirectedEdge(int u, int v, int weight) {
        adjList.get(u).add(new int[]{v, weight});
    }

    public List<Integer> bfs(int start) {
        List<Integer> result = new ArrayList<>();
        boolean[] visited = new boolean[vertices];
        Queue<Integer> queue = new LinkedList<>();
        queue.offer(start);
        visited[start] = true;
        while (!queue.isEmpty()) {
            int node = queue.poll();
            result.add(node);
            for (int[] neighbor : adjList.get(node)) {
                if (!visited[neighbor[0]]) {
                    visited[neighbor[0]] = true;
                    queue.offer(neighbor[0]);
                }
            }
        }
        return result;
    }

    public List<Integer> dfs(int start) {
        List<Integer> result = new ArrayList<>();
        boolean[] visited = new boolean[vertices];
        dfsHelper(start, visited, result);
        return result;
    }

    private void dfsHelper(int node, boolean[] visited, List<Integer> result) {
        visited[node] = true;
        result.add(node);
        for (int[] neighbor : adjList.get(node)) {
            if (!visited[neighbor[0]]) dfsHelper(neighbor[0], visited, result);
        }
    }

    public int[] dijkstra(int source) {
        int[] dist = new int[vertices];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[source] = 0;
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[1] - b[1]);
        pq.offer(new int[]{source, 0});
        while (!pq.isEmpty()) {
            int[] curr = pq.poll();
            int u = curr[0];
            for (int[] neighbor : adjList.get(u)) {
                int v = neighbor[0], w = neighbor[1];
                if (dist[u] + w < dist[v]) {
                    dist[v] = dist[u] + w;
                    pq.offer(new int[]{v, dist[v]});
                }
            }
        }
        return dist;
    }

    public int[] bellmanFord(int source) {
        int[] dist = new int[vertices];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[source] = 0;
        List<int[]> edges = new ArrayList<>();
        for (int u = 0; u < vertices; u++) {
            for (int[] e : adjList.get(u)) edges.add(new int[]{u, e[0], e[1]});
        }
        for (int i = 0; i < vertices - 1; i++) {
            for (int[] e : edges) {
                if (dist[e[0]] != Integer.MAX_VALUE && dist[e[0]] + e[2] < dist[e[1]]) {
                    dist[e[1]] = dist[e[0]] + e[2];
                }
            }
        }
        return dist;
    }

    public List<int[]> primMST() {
        List<int[]> mst = new ArrayList<>();
        boolean[] inMST = new boolean[vertices];
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[2] - b[2]);
        inMST[0] = true;
        for (int[] e : adjList.get(0)) pq.offer(new int[]{0, e[0], e[1]});
        while (!pq.isEmpty() && mst.size() < vertices - 1) {
            int[] edge = pq.poll();
            if (inMST[edge[1]]) continue;
            inMST[edge[1]] = true;
            mst.add(edge);
            for (int[] e : adjList.get(edge[1])) {
                if (!inMST[e[0]]) pq.offer(new int[]{edge[1], e[0], e[1]});
            }
        }
        return mst;
    }

    public boolean hasCycle() {
        boolean[] visited = new boolean[vertices];
        for (int i = 0; i < vertices; i++) {
            if (!visited[i] && cycleDFS(i, visited, -1)) return true;
        }
        return false;
    }

    private boolean cycleDFS(int node, boolean[] visited, int parent) {
        visited[node] = true;
        for (int[] neighbor : adjList.get(node)) {
            if (!visited[neighbor[0]]) {
                if (cycleDFS(neighbor[0], visited, node)) return true;
            } else if (neighbor[0] != parent) return true;
        }
        return false;
    }

    public static void main(String[] args) {
        GraphAlgorithms g = new GraphAlgorithms(6);
        g.addEdge(0, 1, 4);
        g.addEdge(0, 2, 3);
        g.addEdge(1, 2, 1);
        g.addEdge(1, 3, 2);
        g.addEdge(2, 3, 4);
        g.addEdge(3, 4, 2);
        g.addEdge(4, 5, 6);

        System.out.println("BFS from 0: " + g.bfs(0));
        System.out.println("DFS from 0: " + g.dfs(0));
        System.out.println("Dijkstra from 0: " + Arrays.toString(g.dijkstra(0)));
        System.out.println("Bellman-Ford from 0: " + Arrays.toString(g.bellmanFord(0)));
        System.out.println("Has Cycle: " + g.hasCycle());

        System.out.println("\nPrim's MST edges:");
        for (int[] edge : g.primMST()) {
            System.out.println(edge[0] + " - " + edge[1] + " weight " + edge[2]);
        }
    }
}
