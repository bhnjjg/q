public static void infectPortal(World world, BlockPos startPos, long hash) {
    if (world.getBlockState(startPos).getBlock() != Blocks.PORTAL) return;

    // 准备一个排队用的队列
    java.util.Queue<BlockPos> queue = new java.util.LinkedList<>();
    java.util.Set<String> visited = new java.util.HashSet<>();

    // 第一块方块先排进队
    queue.add(startPos);
    visited.add(startPos.toString());
    setHash(startPos, hash);
    setState(startPos, "yes");

    // 开始挨个叫号处理，直到队列里没人了
    while (!queue.isEmpty()) {
        BlockPos current = queue.poll(); // 叫下一个
        boolean foundNewTarget = false;

        // 看看它周围的 6 个面
        for (EnumFacing facing : EnumFacing.VALUES) {
            BlockPos neighbor = current.offset(facing);
            if (world.getBlockState(neighbor).getBlock() == Blocks.PORTAL) {
                Long neighborHash = getHash(neighbor);
                
                // 只要邻居是白板，或者还没染上这个哈希，就把它揪出来
                if (neighborHash == null || neighborHash != hash) {
                    setHash(neighbor, hash);
                    setState(neighbor, "yes");
                    
                    // 如果这个邻居还没排过队，就让它去后面排队
                    if (!visited.contains(neighbor.toString())) {
                        queue.add(neighbor);
                        visited.add(neighbor.toString());
                    }
                    foundNewTarget = true; // 我找到了活干！
                }
            }
        }

        // 【完美契合你的逻辑】：如果这一圈都看完了，没有能干的活了，立刻退休变 no
        if (!foundNewTarget) {
            setState(current, "no");
        }
    }
}