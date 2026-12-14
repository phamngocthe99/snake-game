package org.example.demo.Controller;

import java.util.Deque;

public final class chamvaobanthan {

    private chamvaobanthan() {}

    // true nếu đầu rắn đi vào thân. Nếu không ăn trứng thì đuôi sẽ rời đi nên không tính đuôi.
    public static boolean check(Deque<int[]> snake, int x, int y, boolean willGrow) {
        int i = 0, size = snake.size();
        for (int[] s : snake) {
            i++;
            if (!willGrow && i == size) break;
            if (s[0] == x && s[1] == y) return true;
        }
        return false;
    }
}