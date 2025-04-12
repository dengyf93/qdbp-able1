package com.gitee.qdbp.game;

import java.util.*;

/**
 * 华容道步骤计算
 *
 * @author zhaohuihua
 * @version 20250131
 */
public class HuaRongDao {
    public static void main(String[] args) {
        String string = "437256180";
        int [][] initialBoard = new int[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                int index = i * 3 + j;
                String s = string.substring(index, index + 1);
                initialBoard[i][j] = Integer.parseInt(s);
            }
        }
//        int[][] initialBoard = {
//                {7,0,8},
//                {2,4,5},
//                {1,6,3}
//        };
        solvePuzzle(initialBoard);
    }

    public static void solvePuzzle(int[][] initialBoard) {
        Queue<State> queue = new LinkedList<>();
        Set<String> visited = new HashSet<>();

        // 找到空格的位置
        int x = 0, y = 0;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (initialBoard[i][j] == 0) {
                    x = i;
                    y = j;
                    break;
                }
            }
        }

        State initialState = new State(initialBoard, x, y, new ArrayList<String>());
        queue.add(initialState);
        visited.add(Arrays.deepToString(initialBoard));

        int[][] directions = {{-1, 0, '上'}, {1, 0, '下'}, {0, -1, '左'}, {0, 1, '右'}};

        while (!queue.isEmpty()) {
            State current = queue.poll();
            if (current.isGoal()) {
                System.out.println("Solution Path: " + current.path.size() + "步");
                for (int i = 0; i < current.path.size(); i++) {
                    if (i % 5 == 0) {
                        System.out.println();
                    }
                    System.out.print(current.path.get(i) + " ");
                }
                return;
            }

            for (int[] dir : directions) {
                State nextState = current.move(dir[0], dir[1], (char) dir[2] + " ");
                if (nextState != null) {
                    String stateString = Arrays.deepToString(nextState.board);
                    if (!visited.contains(stateString)) {
                        visited.add(stateString);
                        queue.add(nextState);
                    }
                }
            }
        }

        System.out.println("No solution found.");
    }
}

class State {
    int[][] board;
    int x, y; // 空格的位置
    List<String> path; // 移动路径

    public State(int[][] board, int x, int y, List<String> path) {
        this.board = new int[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                this.board[i][j] = board[i][j];
            }
        }
        this.x = x;
        this.y = y;
        this.path = path;
    }

    public boolean isGoal() {
        int[][] goal = {{1, 2, 3}, {4, 5, 6}, {7, 8, 0}};
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (this.board[i][j] != goal[i][j]) {
                    return false;
                }
            }
        }
        return true;
    }

    public State move(int dx, int dy, String direction) {
        int newX = x + dx;
        int newY = y + dy;
        if (newX < 0 || newX >= 3 || newY < 0 || newY >= 3) {
            return null;
        }
        int[][] newBoard = new int[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                newBoard[i][j] = this.board[i][j];
            }
        }
        newBoard[x][y] = newBoard[newX][newY];
        newBoard[newX][newY] = 0;
        List<String> newPaths = new ArrayList<>();
        if (this.path != null) {
            newPaths.addAll(this.path);
        }
        newPaths.add(direction);
        return new State(newBoard, newX, newY, newPaths);
    }
}
