const fs = require("fs");
const path = require("path");

const sqliteJswasmDir = path.resolve(
    __dirname,
    "../../node_modules/@sqlite.org/sqlite-wasm/sqlite-wasm/jswasm"
);

config.plugins.push({
    apply(compiler) {
        const { RawSource } = compiler.webpack.sources;
        compiler.hooks.thisCompilation.tap("CopySqliteWasmPlugin", (compilation) => {
            compilation.hooks.processAssets.tap(
                {
                    name: "CopySqliteWasmPlugin",
                    stage: compiler.webpack.Compilation.PROCESS_ASSETS_STAGE_ADDITIONAL,
                },
                () => {
                    for (const file of fs.readdirSync(sqliteJswasmDir)) {
                        const fullPath = path.join(sqliteJswasmDir, file);
                        if (fs.statSync(fullPath).isFile()) {
                            compilation.emitAsset(file, new RawSource(fs.readFileSync(fullPath)));
                        }
                    }
                }
            );
        });
    },
});
